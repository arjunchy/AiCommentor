package com.example.aicommentor.service.file;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.event.*;
import com.example.aicommentor.model.JobFile;
import com.example.aicommentor.model.MethodComment;
import com.example.aicommentor.service.git.JGitService;
import com.example.aicommentor.service.jobfile.JobFileService;
import com.example.aicommentor.service.projectjob.ProjectJobService;
import com.example.aicommentor.service.filemethod.FileMethodService;
import com.example.aicommentor.utils.HashUtils;
import com.example.aicommentor.utils.JavaParseUtils;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectFileService implements FileService {

    private final ProjectJobService projectJobService;
    private final ApplicationEventPublisher eventPublisher;
    private final JobFileService jobFileService;
    private final JGitService jGitService;
    private final CommentAugmentor commentAugmenter;
    private final FileMethodService fileMethodService;

    @Override
    public void scanProject(String jobId) {

        var projectJob = projectJobService.get(jobId);
        var folderPath = Path.of(projectJob.getFolderPath());

        if (!Files.exists(folderPath) || !Files.isDirectory(folderPath)) {

            projectJobService.updateStatus(jobId, JobStatus.QUEUED);

            eventPublisher.publishEvent(
                    new ProjectJobFailedEvent(jobId,
                            "Invalid folder path: " + folderPath)
            );
            return;
        }

        try (var stream = Files.walk(folderPath)) {

            var filePaths = stream
                    .filter(Files::isRegularFile)
                    .map(Path::toString)
                    .filter(s -> s.endsWith(".java"))
                    .toList();

            if (filePaths.isEmpty()) {

                projectJobService.updateStatus(jobId, JobStatus.QUEUED);

                eventPublisher.publishEvent(
                        new ProjectJobFailedEvent(jobId,
                                "No Java files found in project")
                );
                return;
            }

            var filteredList = filePaths.stream()
                    .filter(path -> {
                        try {
                            var cu = JavaParseUtils.parseJavaFile(Path.of(path));

                            return JavaParseUtils.getClassOrInterfaceList(cu)
                                    .stream()
                                    .anyMatch(c -> !c.isInterface());

                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .toList();

            jobFileService.creatAll(jobId, filteredList);

            jGitService.prepareGitEnv(jobId);

            eventPublisher.publishEvent(
                    new ProjectScannedEvent(
                            jobId,
                            "Project scanned successfully with %d Java files"
                                    .formatted(filteredList.size())
                    )
            );

        } catch (IOException ex) {

            eventPublisher.publishEvent(
                    new ProjectJobFailedEvent(jobId,
                            "Error scanning project: " + ex.getMessage())
            );
        }
    }

    @Override
    public void uploadFile(String jobId, String jobFileId) throws IOException {

        JobFile jobFile = jobFileService.getComplete(jobFileId);

        var filePath = Path.of(jobFile.getPath());
        var cu = JavaParseUtils.parseJavaFile(filePath);

        var classList = JavaParseUtils.getClassOrInterfaceList(cu);

        boolean hasUpdates = false;

        for (ClassOrInterfaceDeclaration clazz : classList) {

            for (MethodDeclaration method : clazz.getMethods()) {

                String methodHash = HashUtils.getMethodHashFromNode(method);

                var fileMethod = jobFile.getMethods()
                        .stream()
                        .filter(m -> m.getMethodHash().equalsIgnoreCase(methodHash))
                        .findFirst()
                        .orElse(null);

                if (fileMethod == null) continue;

                var comments = fileMethod.getComments()
                        .stream()
                        .collect(Collectors.toMap(
                                MethodComment::getExpressionHash,
                                MethodComment::getCommentContent,
                                (a, b) -> a,
                                LinkedHashMap::new
                        ));

                // Apply AST modifications
                commentAugmenter.visit(method, comments);

                fileMethodService.updateStatus(
                        fileMethod.getId(),
                        JobStatus.COMPLETED
                );

                hasUpdates = true;
            }
        }

        if (!hasUpdates) {
            log.warn("⚠ No methods updated for file {}", jobFileId);
            return;
        }

        // WRITE FILE (ONLY ONCE)
        String updatedCode = cu.toString();
        writeFile(filePath, updatedCode);

        eventPublisher.publishEvent(
                new FileProcessedEvent(
                        jobId,
                        jobFile.getId(),
                        "File successfully updated with comments"
                )
        );
    }

    @Override
    public Path getFilePath(String jobFileId) {
        var jobFile = jobFileService.get(jobFileId);
        return Path.of(jobFile.getPath());
    }

    @Override
    public void writeFile(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }
}