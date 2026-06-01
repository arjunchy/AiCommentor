package com.example.aicommentor.event;

public record GitEnvPreparedEvent(
        String jobId,
        String message
) {}