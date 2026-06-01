package com.example.aicommentor.repository;

import com.example.aicommentor.model.ProjectJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectJobRepository extends JpaRepository<ProjectJob, String> {
    @Query("""
SELECT CASE WHEN COUNT(f) = 0 THEN true ELSE false END
FROM ProjectJob pj
JOIN pj.jobFiles f
WHERE pj.id = :jobId
AND f.jobStatus <> com.example.aicommentor.dto.JobStatus.COMPLETED
""")
    boolean allFilesProcessed(@Param("jobId") String jobId);
}