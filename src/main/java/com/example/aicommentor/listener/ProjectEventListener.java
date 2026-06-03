package com.example.aicommentor.listener;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.event.*;
import com.example.aicommentor.model.MethodComment;
import com.example.aicommentor.repository.MethodCommentRepository;
import com.example.aicommentor.service.jobUpdate.JobUpdateService;
import com.example.aicommentor.service.comment.CommentService;
import com.example.aicommentor.service.connection.ConnectionService;
import com.example.aicommentor.service.file.FileService;
import com.example.aicommentor.service.parser.JavaFileParserService;
import com.example.aicommentor.utils.HashUtils;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProjectEventListener {

    private final JobUpdateService jobUpdateService;
    private final ConnectionService connectionService;
    private final JavaFileParserService javaFileParserService;
    private final CommentService commentService;
    private final FileService fileService;
    private final MethodCommentRepository methodCommentRepository;

    // =========================
    // PROJECT START
    // =========================
    @EventListener(ProjectJobQueueEvent.class)
    public void handle(ProjectJobQueueEvent event) {
        fileService.scanProject(event.jobId());
    }

    // =========================
    // GENERIC STATUS UPDATES
    // =========================
    @EventListener(ProjectEvent.class)
    public void handle(ProjectEvent event) {

        if (event == null) return;

        jobUpdateService.sendJobUpdate(
                event.jobId(),
                event.status(),
                event.message()
        );

        connectionService.emit(
                event.jobId(),
                event.status(),
                event.message()
        );
    }

    // =========================
    // GIT READY → PARSE FILES
    // =========================
    @EventListener(GitEnvPreparedEvent.class)
    public void handle(GitEnvPreparedEvent event) {

        connectionService.emit(
                event.jobId(),
                JobStatus.GIT_ENVIRONMENT_SET,
                event.message()
        );

        javaFileParserService.parseAll(event.jobId());
    }

    // =========================
    // AI RESPONSE → SAVE COMMENT
    // =========================
    @EventListener(AiResponseGeneratedEvent.class)
    @Transactional
    public void handle(AiResponseGeneratedEvent event) {

        commentService.extract(
                event.jobId(),
                event.jobFileId(),
                event.methodId(),
                event.rawAiResponse()
        );
    }

    @EventListener(FileReadyForWriteEvent.class)
    public void handle(FileReadyForWriteEvent event) throws Exception {

        log.info("✍️ Writing comments into file jobFileId={}", event.jobFileId());

        Path filePath = fileService.getFilePath(event.jobFileId());

        CompilationUnit cu = StaticJavaParser.parse(filePath);

        List<MethodComment> comments =
                methodCommentRepository.findByFileMethod_JobFile_Id(event.jobFileId());

        // ── DEBUG ──────────────────────────────────────────
        log.info("📦 Comments in DB: {}", comments.size());
        log.info("📄 Methods in AST: {}", cu.findAll(MethodDeclaration.class).size());

        cu.findAll(MethodDeclaration.class).forEach(method -> {
            String astHash = HashUtils.getMethodHashFromNode(method);
            log.info("🔑 AST hash [{}]: {}", method.getNameAsString(), astHash);
        });

        comments.forEach(c ->
                log.info("🗄️ DB hash: {}", c.getExpressionHash())
        );
        // ── END DEBUG ──────────────────────────────────────

        cu.findAll(MethodDeclaration.class).forEach(method -> {

            String methodHash = HashUtils.getMethodHashFromNode(method);

            comments.stream()
                    .filter(c -> c.getExpressionHash().equals(methodHash))
                    .findFirst()
                    .ifPresent(comment -> {
                        log.info("✅ Hash matched! Writing comment to method: {}", method.getNameAsString());
                        method.setBlockComment(comment.getCommentContent());
                    });
        });

        fileService.writeFile(filePath, cu.toString());

        log.info("✅ File updated successfully");
    }

    // =========================
    // FINAL COMPLETION
    // =========================
    @EventListener(FileProcessedEvent.class)
    public void handle(FileProcessedEvent event) {

        jobUpdateService.complete(event.jobId(), event.jobFileId());
    }
}