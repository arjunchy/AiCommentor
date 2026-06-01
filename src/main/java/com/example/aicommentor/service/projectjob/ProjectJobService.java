package com.example.aicommentor.service.projectjob;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.ProjectJob;

public interface ProjectJobService {
    ProjectJob create(String path);

    ProjectJob get(String jobId);

    void updateStatus(String jobId, JobStatus jobStatus);

    boolean allFilesProcessed(String jobId);
}
