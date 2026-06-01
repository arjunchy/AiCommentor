package com.example.aicommentor.service.comment;

public interface CommentService {
    void generate(String jobId, String jobFileId, String methodId);

    void extract(String jobId, String jobFileId, String methodId, String rawAiResponse);
}
