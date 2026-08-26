package org.infinispan;

import java.util.concurrent.CompletionStage;

import org.infinispan.agent.AgentFactory;
import org.infinispan.distribution.ch.ConsistentHash;

public interface Agent {

    void init();

    void populate();

    CompletionStage<Long> waitDataRehash();

    void showOccupancy();

    ConsistentHash getConsistentHash();

    int logSegmentMovement(ConsistentHash before);

    CompletionStage<Metric> warmup();

    CompletionStage<Metric> execute(int offset);

    Main.Scaler.AgentSection configuration();

    void stop();

    static Agent create(Main.Scaler.AgentSection configuration) throws Throwable {
        return AgentFactory.create(configuration);
    }
}
