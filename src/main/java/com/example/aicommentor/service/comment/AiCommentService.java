package com.example.aicommentor.service.comment;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.event.AiResponseGeneratedEvent;
import com.example.aicommentor.event.FileReadyForWriteEvent;
import com.example.aicommentor.model.FileMethod;
import com.example.aicommentor.model.MethodComment;
import com.example.aicommentor.service.filemethod.FileMethodCacheService;
import com.example.aicommentor.service.filemethod.FileMethodService;
import com.example.aicommentor.service.jobfile.JobFileService;
import com.example.aicommentor.service.jobfile.JobFileServiceImp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiCommentService implements CommentService {

    private final FileMethodCacheService fileMethodCacheService;
    private final FileMethodService fileMethodService;
    private final ChatClient chatClient;
    private final ApplicationEventPublisher eventPublisher;
    private final com.example.aicommentor.service.comment.MethodCommentsService methodCommentsService;
    private final JobFileService jobFileService;

    @Override
    public void generate(String jobId, String jobFileId, String methodId) {

        log.info("🔥 AI GENERATION STARTED: {}", methodId);

        FileMethod method = fileMethodService.getById(methodId);
        if (method == null) {
            log.error("Method not found {}", methodId);
            return;
        }

        var cache = fileMethodCacheService.get(method.getMethodHash());
        if (cache == null) {
            log.error("Cache missing {}", methodId);
            return;
        }

        fileMethodService.updateStatus(methodId, JobStatus.PROCESSING);

        String response;

        try {
            log.info("⚡ Calling AI model...");

            response = chatClient
                    .prompt("Explain this Java method and generate clean JavaDoc:\n\n"
                            + cache.getMethodBody())
                    .call()
                    .content();

            log.info("⚡ AI CALL FINISHED");

        } catch (Exception e) {
            log.error("❌ AI CALL FAILED", e);
            fileMethodService.updateStatus(methodId, JobStatus.FAILED);
            return;
        }

        if (response == null || response.isBlank()) {
            log.error("❌ EMPTY AI RESPONSE");
            fileMethodService.updateStatus(methodId, JobStatus.FAILED);
            return;
        }

        log.info("✅ AI RESPONSE RECEIVED");

        fileMethodService.updateStatus(methodId, JobStatus.COMMENTS_GENERATED_BY_AI);

        eventPublisher.publishEvent(
                new AiResponseGeneratedEvent(
                        jobId,
                        jobFileId,
                        methodId,
                        response,
                        "AI response generated"
                )
        );
    }

    @Override
    public void extract(String jobId, String jobFileId, String methodId, String rawAiResponse) {

        log.info("💾 Extracting comment for {}", methodId);

        if (rawAiResponse == null || rawAiResponse.isBlank()) {
            log.warn("Empty AI response {}", methodId);
            return;
        }

        FileMethod fileMethod = fileMethodService.getById(methodId);

        MethodComment comment = MethodComment.builder()
                .fileMethod(fileMethod)
                .expressionHash(fileMethod.getMethodHash())
                .commentContent(rawAiResponse)
                .build();

        methodCommentsService.save(comment);

        log.info("✅ Saved comment {}", methodId);

        eventPublisher.publishEvent(
                new FileReadyForWriteEvent(
                        jobId,
                        fileMethod.getJobFile().getId(),
                        "Comment saved"
                )
        );

        boolean allDone = jobFileService.allMethodsProcessed(jobFileId);
        if (allDone) {
            eventPublisher.publishEvent(
                    new FileReadyForWriteEvent(jobId, jobFileId, "All comments saved")
            );
        }
    }
}