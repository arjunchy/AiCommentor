package com.example.aicommentor.service.projectjob;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.ProjectJob;
import com.example.aicommentor.repository.ProjectJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ProjectJobServiceImp implements ProjectJobService {

    private final ProjectJobRepository projectJobRepository;

    @Override
    public ProjectJob create(String path) {
        final var projectJob = ProjectJob.builder()
                .folderPath(path)
                .jobStatus(JobStatus.QUEUED)
                .createdAt(Instant.now())
                .build();

        return projectJobRepository.save(projectJob);
    }

    @Override
    public ProjectJob get(String jobId) {
        return projectJobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Project Job not found"));
    }

    @Override
    public void updateStatus(String jobId, JobStatus jobStatus) {
        final var projectJob = get(jobId);
        projectJob.setJobStatus(jobStatus);
        projectJobRepository.save(projectJob);
    }

    @Override
    public boolean allFilesProcessed(String jobId) {
        return projectJobRepository.allFilesProcessed(jobId);
    }
}