package org.infinispan;

import static org.infinispan.commons.internal.InternalCacheNames.PROTOBUF_METADATA_CACHE_NAME;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.infinispan.client.hotrod.RemoteCache;
import org.infinispan.client.hotrod.RemoteCacheManager;
import org.infinispan.client.hotrod.configuration.ClientIntelligence;
import org.infinispan.client.hotrod.impl.ConfigurationProperties;
import org.infinispan.commons.api.query.Query;
import org.infinispan.commons.configuration.io.ConfigurationResourceResolvers;
import org.infinispan.commons.dataconversion.MediaType;
import org.infinispan.commons.util.FileLookupFactory;
import org.infinispan.configuration.cache.CacheMode;
import org.infinispan.configuration.cache.ConfigurationBuilder;
import org.infinispan.configuration.global.GlobalConfigurationBuilder;
import org.infinispan.configuration.parsing.ConfigurationBuilderHolder;
import org.infinispan.configuration.parsing.ParserRegistry;
import org.infinispan.manager.DefaultCacheManager;
import org.infinispan.manager.EmbeddedCacheManager;
import org.infinispan.protostream.GeneratedSchema;
import org.infinispan.transaction.TransactionMode;

public interface InfinispanHolder {

   Logger LOG = LogManager.getLogger(InfinispanHolder.class);

   void start();

   void put(String key, Object value);

   int size();

   Query<?> query(String query);

   void stop();

   static InfinispanHolder create(boolean embedded, String name) throws IOException {
      if (embedded)
         return Embedded.create(name);

      return Remote.create(name);
   }

   final class Embedded implements InfinispanHolder {
      private final EmbeddedCacheManager ecm;
      private final String name;
      private Cache<String, Object> cache;

      private Embedded(EmbeddedCacheManager ecm, String name) {
         this.ecm = ecm;
         this.name = name;
      }

      private static InfinispanHolder create(String name) throws IOException {
         long pid = ProcessHandle.current().pid();
         ConfigurationBuilderHolder holder = parseConfiguration("configuration/dist-sync.xml");
         GlobalConfigurationBuilder builder = holder.getGlobalConfigurationBuilder();
         builder.serialization().addContextInitializer(new ReproducerGeneratedSchemaImpl());
         builder.globalState().enabled(true)
               .persistentLocation(Path.of("target", Long.toString(pid)).toAbsolutePath().toString());
         builder.jmx().enabled(true)
               .domain("org.infinispan");

         EmbeddedCacheManager ecm = new DefaultCacheManager(holder, true);
         return new Embedded(ecm, name);
      }

      private static ConfigurationBuilderHolder parseConfiguration(String config) throws IOException {
         try (InputStream is = FileLookupFactory.newInstance().lookupFileStrict(config, Thread.currentThread().getContextClassLoader())) {
            return new ParserRegistry().parse(is, ConfigurationResourceResolvers.DEFAULT, MediaType.APPLICATION_XML);
         }
      }

      public void start() {
         try {
            ConfigurationBuilder cb = new ConfigurationBuilder();
            cb.clustering().cacheMode(CacheMode.LOCAL);
            cb.transaction().transactionMode(TransactionMode.NON_TRANSACTIONAL);
            cb.persistence().addSoftIndexFileStore().purgeOnStartup(true);
            cb.persistence().passivation(true);
            cb.encoding().mediaType(MediaType.APPLICATION_PROTOSTREAM);

//            cb.indexing().enabled(true)
//                  .storage(IndexStorage.FILESYSTEM)
//                  .addIndexedEntities(CacheValue.class);
//
//            cb.persistence().addSoftIndexFileStore();
//            cb.encoding().mediaType(MediaType.APPLICATION_PROTOSTREAM);
//            cb.statistics().enabled(true);
//
//            cb.memory()
//                  .maxCount(25000000)
//                  .whenFull(EvictionStrategy.REMOVE);
//
//            cb.clustering().cacheMode(CacheMode.DIST_SYNC);
//
            ecm.defineConfiguration(name, cb.build());
            cache = ecm.getCache(name);
         } catch (Exception e) {
            LOG.error("Failed creating cache", e);
            throw new RuntimeException("Failed created cache", e);
         }
      }

      public void put(String key, Object value) {
         cache.put(key, value);
      }

      public int size() {
//         return cache.size();
         try (Stream<Map.Entry<String, Object>> entries = cache.entrySet().stream()) {
            return (int) entries.filter(ignore -> true).count();
         }
      }

      public Query<?> query(String query) {
         return cache.query(query);
      }

      public void stop() {
         ecm.stop();
      }
   }

   final class Remote implements InfinispanHolder {

      private static final String CACHE_CONFIGURATION_YAML = """
<CACHE_NAME>:
   distributedCache:
      mode: "SYNC"
      remote-timeout: 30000
      owners: "2"
      statistics: "true"
      encoding:
         mediaType: "application/x-protostream"
      locking:
         acquire-timeout: 20000
      persistence:
         passivation: "false"
         fileStore:
            purge: "false"
            shared: "false"
            data:
               path: "data"
            index:
               path: "index"
            writeBehind:
               modificationQueueSize: "2048"
      memory:
         maxCount: "1000"
         whenFull: "REMOVE"
""";
      //      indexing:
//         enabled: "true"
//            indexedEntities:
//               - "reproducer.CacheValue"
//               - "reproducer.SFTTRS"
      private final RemoteCacheManager rcm;
      private final String name;
      private RemoteCache<String, Object> cache;

      public Remote(RemoteCacheManager rcm, String name) {
         this.rcm = rcm;
         this.name = name;
      }

      private static InfinispanHolder create(String name) {
         org.infinispan.client.hotrod.configuration.ConfigurationBuilder builder = new org.infinispan.client.hotrod.configuration.ConfigurationBuilder();
         builder.addServer()
               .host("127.0.0.1")
               .port(ConfigurationProperties.DEFAULT_HOTROD_PORT);

         builder.security()
               .authentication()
               .username("admin")
               .password("password");

         builder.addJavaSerialAllowList("org.infinispan.*");
         builder.addContextInitializer(new ReproducerGeneratedSchemaImpl());

         builder.clientIntelligence(ClientIntelligence.BASIC);

         builder.remoteCache(name)
               .configuration(CACHE_CONFIGURATION_YAML.replace("<CACHE_NAME>", name));

         builder.socketTimeout(300_000);

         RemoteCacheManager rcm = new RemoteCacheManager(builder.build());
         return new Remote(rcm, name);
      }

      @Override
      public void start() {
         try {
            rcm.administration().schemas()
                  .createOrUpdate(new ReproducerGeneratedSchemaImpl());
         } catch (Exception ignore) {
            tryOldSchemaUpload();
         }

         cache = rcm.getCache(name);
      }

      private void tryOldSchemaUpload() {
         RemoteCache<String, String> c = rcm.getCache(PROTOBUF_METADATA_CACHE_NAME);

         GeneratedSchema schema = new ReproducerGeneratedSchemaImpl();
         c.put(schema.getProtoFileName(), schema.getProtoFile());
      }

      @Override
      public void put(String key, Object value) {
         cache.put(key, value);
      }

      @Override
      public int size() {
         return cache.size();
      }

      @Override
      public Query<?> query(String query) {
         return cache.query(query);
      }

      @Override
      public void stop() {
         rcm.stop();
      }
   }
}
