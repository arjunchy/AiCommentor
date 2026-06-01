package com.example.aicommentor.service.jobUpdate;

import com.example.aicommentor.dto.JobStatus;

public interface JobUpdateService {
    void sendJobUpdate(String s,
                       JobStatus status,
                       String message);

    void complete(String jobId,
                  String jobFileId);
}
