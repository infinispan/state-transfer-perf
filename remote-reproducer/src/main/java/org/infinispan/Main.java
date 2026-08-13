package org.infinispan;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.infinispan.commons.api.query.Query;
import org.infinispan.commons.util.CloseableIterator;
import org.infinispan.protostream.GeneratedSchema;
import org.infinispan.protostream.annotations.ProtoSchema;
import org.jgroups.util.Util;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;


public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);

    private static final String CACHE_VALUE_QUERY = """
SELECT
    Type_of_SFT,
    SUM(Count_of_UTI)
FROM
    reproducer.CacheValue
WHERE
    Received_Report_Date BETWEEN :start AND :end
GROUP BY
    Type_of_SFT
ORDER BY
    Type_of_SFT
""";

    private static final String SFTTRS_VALUE_QUERY = """
SELECT
    Reporting_counterparty,
    Other_counterparty,
    Unique_Transaction_Identifier_UTI,
    COUNT(Unique_Transaction_Identifier_UTI)
FROM
    reproducer.SFTTRS
WHERE
    Received_Report_Date BETWEEN :start AND :end
GROUP BY
    Reporting_counterparty,
    Other_counterparty,
    Unique_Transaction_Identifier_UTI
HAVING
    COUNT(Unique_Transaction_Identifier_UTI)>1
ORDER BY
    Reporting_counterparty,
    Other_counterparty,
    Unique_Transaction_Identifier_UTI
""";

    @Command(name = "reproducer", version = "0.0.1", mixinStandardHelpOptions = true)
    public static final class Reproducer implements Runnable {

        @Option(names = "--size", description = "Number of entries to create", defaultValue = "1000000")
        private int size;

        @Option(names = "--hit-ratio", description = "The query hit ratio", defaultValue = "0.5")
        private float hitRatio;

        @Option(names = "--start", description = "Start interval to query", defaultValue = "-1")
        private long start;

        @Option(names = "--embedded", description = "Utilize an embedded Infinispan", defaultValue = "false")
        private boolean embedded;

        @Option(names = "--name", description = "Name of the cache to utilize", defaultValue = "reproducer-cache")
        private String cacheName;

        @Override
        public void run() {
           try {
              throwingRun();
           } catch (Throwable e) {
               LOG.error("Failed running reproducer", e);
              throw new RuntimeException(e);
           }
        }

        private void throwingRun() throws Throwable {
            InfinispanHolder holder = InfinispanHolder.create(embedded, cacheName);

            holder.start();

            long startInterval = System.currentTimeMillis();
            long endInterval = startInterval + (long) (hitRatio * size);

            if (start > 0) {
                startInterval = start;
                endInterval = startInterval + (long) (hitRatio * size);
                LOG.info("Skipping populating and only run queries between {} and {}", startInterval, endInterval);
            } else {
                populate(holder, startInterval);
            }

            //query(holder, startInterval, endInterval);

            holder.stop();
        }

        private void query(InfinispanHolder holder, long startInterval, long endInterval) {
            Query<?> query = holder.query(SFTTRS_VALUE_QUERY);
            query.setParameter("start", Long.toString(startInterval));
            query.setParameter("end", Long.toString(endInterval));
            long start = System.nanoTime();
            CloseableIterator<?> it = query.iterator();
            int counter = 0;
            while (it.hasNext()) {
                it.next();
                counter++;
            }

            long afterCount = System.nanoTime();
            it.close();

            LOG.info("Query had {} elements", counter);
            LOG.info("Took {} to iterate", Util.printTime(afterCount - start, TimeUnit.NANOSECONDS));
        }

        private void populate(InfinispanHolder holder, long now) {
            LOG.info("Populating cache with {} entries", size);

            final int print = size / 10;
            final int numThreads = 50;
            AtomicInteger generate = new AtomicInteger(1);
            CountDownLatch latch = new CountDownLatch(numThreads);

            long start = System.nanoTime();

            StringBuilder completion = new StringBuilder();
            CompletableFuture<?>[] cfs = new CompletableFuture[numThreads];

            LOG.info("Utilize date interval {} AND {} with a hit ratio of {}%", now, now + size, (hitRatio * 100));

            for (int i = 0; i < numThreads; i++) {
                cfs[i] = CompletableFuture.runAsync(() -> {
                    while (true) {
                        final int key = generate.getAndIncrement();
                        Object payload = SFTTRS.create(now + key);
                        if (key > size)
                            break;

                        try {
                            holder.put(Integer.toString(key), payload);
                        } catch (Throwable t) {
                            LOG.error("Failed inserting key {}", key);
                        }

                        if (print > 0 && key > 0 && key % print == 0) {
                            synchronized (completion) {
                                completion.append("=");
                                LOG.info("Populating: {}", completion.toString());
                            }
                        }
                    }
                    latch.countDown();
                }, Executors.newVirtualThreadPerTaskExecutor());
            }

            try {
                while (true) {
                    LOG.info("Waiting cache populating");
                    int progress = generate.get();
                    if (!latch.await(5, TimeUnit.MINUTES)) {
                        if (progress != generate.get()) continue;
                        LOG.warn("Took too long populating the cache");
                        throw new IllegalStateException("Timed out to populate the cache");
                    }
                    break;
                }

                CompletableFuture.allOf(cfs).get(3, TimeUnit.MINUTES);
            } catch (InterruptedException | ExecutionException | TimeoutException e) {
                LOG.error("Failed populating cache", e);
                throw new RuntimeException(e);
            }

            long populateTime = System.nanoTime() - start;
            long sizeStart = System.nanoTime();
            int cacheSize = -1;
            try {
                cacheSize = holder.size();
            } catch (Throwable t) {
                LOG.error("Failed retrieving cache size", t);
            }
            long sizeTime = System.nanoTime() - sizeStart;

            LOG.info("Finished populating cache after: {}, size is {} ({})", Util.printTime(populateTime, TimeUnit.NANOSECONDS), cacheSize, Util.printTime(sizeTime, TimeUnit.NANOSECONDS));
        }
    }

    public static void main( String[] args ) {
        int exitCode = new CommandLine(new Reproducer()).execute(args);
        System.exit(exitCode);
    }

    @ProtoSchema(
          schemaPackageName = "reproducer",
          includeClasses = {
                CacheValue.class,
                SFTTRS.class,
          }
    )
    public interface ReproducerGeneratedSchema extends GeneratedSchema { }
}
