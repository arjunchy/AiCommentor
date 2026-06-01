package com.example.aicommentor.service.filemethod;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.FileMethod;

import java.util.List;

public interface FileMethodService {

    void saveAll(List<FileMethod> methods);

    List<FileMethod> getByJobId(String jobId);

    void save(FileMethod fileMethod);

    void updateStatus(String methodId, JobStatus jobStatus);

    FileMethod getById(String methodId);

    boolean existsByMethodHash(String methodHash);
}