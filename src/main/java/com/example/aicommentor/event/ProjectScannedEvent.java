package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record ProjectScannedEvent(String jobId, String message) implements ProjectEvent {

    @Override
    public JobStatus status(){
        return JobStatus.PROJECT_SCANNED;
    }
}
