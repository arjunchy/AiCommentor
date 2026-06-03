package com.example.aicommentor.service.jobfile;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.JobFile;
import com.example.aicommentor.repository.JobFileRepository;
import com.example.aicommentor.service.projectjob.ProjectJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class JobFileServiceImp implements JobFileService{
    private final ProjectJobService projectJobService;
    private final JobFileRepository jobFileRepository;

    @Override
    public List<JobFile> creatAll(String jobId, List<String> filePaths) {

        var projectJob = projectJobService.get(jobId);

        var jobFiles = filePaths.stream()
                .map(path -> JobFile.builder()
                        .job(projectJob)
                        .jobStatus(JobStatus.QUEUED)
                        .path(path)
                        .build())
                .toList();

        return jobFileRepository.saveAll(jobFiles);
    }

    @Override
    public List<JobFile> getJobFiles(String jobId) {
        return jobFileRepository.findAllByJobId(jobId);
    }

    @Override
    public void updateStatus(String id, JobStatus status) {
        var jobFile = get(id);
        jobFile.setJobStatus(status);
        jobFileRepository.save(jobFile);
    }

    @Override
    public JobFile get(String id) {
        return jobFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job File not found: " + id));
    }

    @Override
    public JobFile getJobFileWithMethods(String id) {
        return jobFileRepository.getJobFileWithMethods(id)
                .orElseThrow(() -> new RuntimeException("Job File not found: " + id));
    }

    @Override
    public JobFile getComplete(String jobFileId) {
        return jobFileRepository.getComplete(jobFileId)
                .orElseThrow(() -> new RuntimeException("Job File not found: " + jobFileId));
    }

    @Override
    public boolean allMethodsProcessed(String jobFileId) {
        return jobFileRepository.allMethodsProcessed(jobFileId);
    }
}