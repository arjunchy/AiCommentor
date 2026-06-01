package com.example.aicommentor.repository;

import com.example.aicommentor.model.MethodComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MethodCommentRepository extends JpaRepository<MethodComment, String> {
    List<MethodComment> findByFileMethod_JobFile_Id(String jobFileId);
}
