package com.example.aicommentor.service.comment;

import com.example.aicommentor.model.MethodComment;

import java.util.Set;

public interface MethodCommentsService {

    void saveAll(Set<MethodComment> comments);

    MethodComment save(MethodComment comment);
}