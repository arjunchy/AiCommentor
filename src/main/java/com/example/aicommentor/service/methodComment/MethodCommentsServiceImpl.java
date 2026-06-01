package com.example.aicommentor.service.methodComment;

import com.example.aicommentor.model.MethodComment;
import com.example.aicommentor.repository.MethodCommentRepository;
import com.example.aicommentor.service.comment.MethodCommentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class MethodCommentsServiceImpl implements MethodCommentsService {

    private final MethodCommentRepository repository;

    @Override
    public void saveAll(Set<MethodComment> comments) {
        repository.saveAll(comments);
    }

    @Override
    public MethodComment save(MethodComment comment) {
        return repository.save(comment);
    }
}
