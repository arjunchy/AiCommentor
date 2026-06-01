package com.example.aicommentor.repository;

import com.example.aicommentor.model.FileMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileMethodRepository extends JpaRepository<FileMethod, String> {

    List<FileMethod> findByJobFile_Job_Id(String jobId);

    boolean existsByMethodHash(String methodHash);
}