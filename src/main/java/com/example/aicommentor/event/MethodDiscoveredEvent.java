package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record MethodDiscoveredEvent(
        String jobId,
        String jobFileId,
        String methodId,
        String message
) implements ProjectEvent {

    @Override
    public JobStatus status() {
        return JobStatus.PROJECT_SCANNED;
    }
}

