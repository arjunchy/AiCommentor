package com.example.aicommentor.listener;

import com.example.aicommentor.event.MethodDiscoveredEvent;
import com.example.aicommentor.service.comment.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

@Component
@RequiredArgsConstructor
public class MethodDiscoveredEventListener {

    private final CommentService commentService;

    @Async("aiCommentorExecutor")
    @EventListener(MethodDiscoveredEvent.class)
    public void handle(MethodDiscoveredEvent event) {

        commentService.generate(
                event.jobId(),
                event.jobFileId(),
                event.methodId()
        );
    }
}