package com.example.aicommentor.service.connection;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.dto.JobUpdate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ConnectionService {
    JobUpdate open(String path);

    SseEmitter get(String jobId);

    void emit(String jobId, JobStatus status, String message);
}
