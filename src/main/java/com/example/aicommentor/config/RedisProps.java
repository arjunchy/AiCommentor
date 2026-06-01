package com.example.aicommentor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

@Data
@ConfigurationProperties(prefix = "spring.redis")
public class RedisProps {

    private String host = "localhost";
    private int port = 6379;

    public RedisConnectionFactory createConnectionFactory() {
        return new LettuceConnectionFactory(host, port);
    }
}