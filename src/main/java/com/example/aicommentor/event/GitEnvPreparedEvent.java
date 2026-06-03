package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record GitEnvPreparedEvent(String jobId, String message) implements ProjectEvent {
    @Override
    public JobStatus status() {
        return JobStatus.GIT_ENVIRONMENT_SET;
    }
}