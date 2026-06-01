package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record FileProcessedEvent(String jobId, String jobFileId,
                                 String message) implements ProjectEvent {

    @Override
    public JobStatus status() {
        return JobStatus.FILE_PROCCESSED;
    }
}
