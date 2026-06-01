package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public record FileReadyForWriteEvent(
        String jobId,
        String jobFileId,
        String message
) implements ProjectEvent {

    @Override
    public JobStatus status() {
        return JobStatus.COMMENTS_GENERATED_BY_AI;
    }
}