package org.xolo.taskforge.worker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class JobConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(JobConsumer.class);

    private static final String STREAM = "taskforge:jobs";
    private static final String GROUP = "taskforge-workers";

    private final String consumerName =
            "worker-" + UUID.randomUUID();

    private final StringRedisTemplate redis;

    public JobConsumer(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Scheduled(fixedDelay = 100)
    public void consume() {

        List<MapRecord<String, Object, Object>> records =
                redis.opsForStream().read(
                        Consumer.from(GROUP, consumerName),
                        StreamReadOptions.empty()
                                .count(1)
                                .block(Duration.ofSeconds(2)),
                        StreamOffset.create(
                                STREAM,
                                ReadOffset.lastConsumed()
                        )
                );

        if (records == null || records.isEmpty()) {
            return;
        }

        for (var record : records) {

            var data = record.getValue();

            log.info("Processing job: {}", data.get("jobId"));
            log.info("Title: {}", data.get("title"));

//TODO: AI Inference
            redis.opsForStream().acknowledge(
                    STREAM,
                    GROUP,
                    record.getId()
            );

            log.info("Acknowledged job: {}", data.get("jobId"));
        }
    }
}