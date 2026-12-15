package org.xolo.taskforge.api.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class JobProducer {

    private static final String STREAM = "taskforge:jobs";

    private final StringRedisTemplate redis;

    public JobProducer(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public UUID publish(String title, String content) {

        UUID jobId = UUID.randomUUID();

        redis.opsForStream().add(
                STREAM,
                Map.of(
                        "jobId", jobId.toString(),
                        "title", title,
                        "content", content
                )
        );

        return jobId;
    }
}