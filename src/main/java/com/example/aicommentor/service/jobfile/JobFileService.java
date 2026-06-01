package com.example.aicommentor.service.jobfile;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.JobFile;

import java.util.List;

public interface JobFileService {

    List<JobFile> creatAll(String jobId, List<String> filteredList);

    List<JobFile> getJobFiles(String jobId);

    void updateStatus(String id, JobStatus jobStatus);

    JobFile get(String id);

    JobFile getJobFileWithMethods(String id);

    JobFile getComplete(String jobFileId);

    boolean allMethodsProcessed(String jobFileId);
}