package com.example.aicommentor.repository;

import com.example.aicommentor.model.JobFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobFileRepository extends JpaRepository<JobFile, String> {

    @Query("SELECT jf FROM JobFile jf WHERE jf.job.id = :jobId")
    List<JobFile> findAllByJobId(@Param("jobId") String jobId);

    @Query("""
           SELECT jf FROM JobFile jf
           LEFT JOIN FETCH jf.methods
           WHERE jf.id = :jobFileId
           """)
    Optional<JobFile> getJobFileWithMethods(@Param("jobFileId") String jobFileId);

    @Query("""
           SELECT jf FROM JobFile jf
           LEFT JOIN FETCH jf.methods fm
           LEFT JOIN FETCH fm.comments
           WHERE jf.id = :jobFileId
           """)
    Optional<JobFile> getComplete(@Param("jobFileId") String jobFileId);

    // FIXED VERSION (you MUST correct field name inside FileMethod)
    @Query("""
       SELECT COUNT(fm) = 0
       FROM JobFile jf
       JOIN jf.methods fm
       WHERE jf.id = :jobFileId
       AND fm.jobStatus <> com.example.aicommentor.dto.JobStatus.COMPLETED
       """)
    boolean allMethodsProcessed(@Param("jobFileId") String jobFileId);
}