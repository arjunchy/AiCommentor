package com.example.aicommentor.service.filemethod;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.model.FileMethod;
import com.example.aicommentor.repository.FileMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FileMethodServiceImpl implements FileMethodService {

    private final FileMethodRepository fileMethodRepository;

    @Override
    public void save(FileMethod fileMethod) {
        fileMethodRepository.save(fileMethod);
    }

    @Override
    public void saveAll(List<FileMethod> methods) {
        fileMethodRepository.saveAll(methods);
    }

    @Override
    public List<FileMethod> getByJobId(String jobId) {
        return fileMethodRepository.findByJobFile_Job_Id(jobId);
    }

    @Override
    public FileMethod getById(String methodId) {
        return fileMethodRepository.findById(methodId)
                .orElse(null);
    }

    @Override
    public void updateStatus(String methodId, JobStatus jobStatus) {
        FileMethod method = fileMethodRepository.findById(methodId)
                .orElseThrow(() -> new RuntimeException("Method not found: " + methodId));

        method.setJobStatus(jobStatus);
        fileMethodRepository.save(method);
    }

    @Override
    public boolean existsByMethodHash(String methodHash) {
        return fileMethodRepository.existsByMethodHash(methodHash);
    }
}