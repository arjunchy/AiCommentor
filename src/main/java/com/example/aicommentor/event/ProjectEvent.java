package com.example.aicommentor.event;

import com.example.aicommentor.dto.JobStatus;

public interface ProjectEvent {
    String jobId();
    JobStatus status();
    String message();
}
