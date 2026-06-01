package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record ProjectJobQueueEvent(String jobId, String message) implements ProjectEvent {

    @Override
    public JobStatus status() {
        return JobStatus.QUEUED;
    }
}
