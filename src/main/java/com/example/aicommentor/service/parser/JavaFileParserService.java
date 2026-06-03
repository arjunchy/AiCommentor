package com.example.aicommentor.service.parser;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.event.MethodDiscoveredEvent;
import com.example.aicommentor.model.FileMethod;
import com.example.aicommentor.model.FileMethodCache;
import com.example.aicommentor.model.JobFile;
import com.example.aicommentor.service.filemethod.FileMethodCacheService;
import com.example.aicommentor.service.filemethod.FileMethodService;
import com.example.aicommentor.service.jobfile.JobFileService;
import com.example.aicommentor.utils.HashUtils;
import com.example.aicommentor.utils.JavaParseUtils;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JavaFileParserService implements FileParser {

    private final JobFileService jobFileService;
    private final FileMethodService fileMethodService;
    private final FileMethodCacheService fileMethodCacheService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void parseAll(String jobId) {

        var jobFiles = jobFileService.getJobFiles(jobId);

        for (JobFile jobFile : jobFiles) {

            // ❌ FIX: DO NOT skip based on QUEUED status
            // Always parse file once
            parse(jobFile);
        }
    }

    private void parse(JobFile jobFile) {

        jobFileService.updateStatus(jobFile.getId(), JobStatus.PROCESSING);

        try {
            var cu = JavaParseUtils.parseJavaFile(Path.of(jobFile.getPath()));
            var classList = JavaParseUtils.getClassOrInterfaceList(cu);

            for (ClassOrInterfaceDeclaration clazz : classList) {

                for (MethodDeclaration method : clazz.getMethods()) {

                    if (method.getBody().isEmpty()) continue;

                    String methodHash = HashUtils.getMethodHashFromNode(method);

                    // ✅ check DB to avoid duplicates
                    boolean exists = fileMethodService.existsByMethodHash(methodHash);

                    if (exists) {
                        log.info("Skipping existing method: {}.{}",
                                clazz.getNameAsString(),
                                method.getNameAsString());
                        continue;
                    }

                    String methodId = UUID.randomUUID().toString();

                    FileMethod fileMethod = FileMethod.builder()
                            .id(methodId)
                            .jobFile(jobFile)
                            .methodName(method.getNameAsString())
                            .methodHash(methodHash)
                            .jobStatus(JobStatus.QUEUED)
                            .build();

                    fileMethodService.save(fileMethod);

                    FileMethodCache cache = FileMethodCache.builder()
                            .id(methodHash)
                            .methodBody(method.getBody().get().toString())
                            .build();

                    fileMethodCacheService.save(cache);

                    eventPublisher.publishEvent(
                            new MethodDiscoveredEvent(
                                    jobFile.getJob().getId(),
                                    jobFile.getId(),
                                    methodId,
                                    clazz.getNameAsString() + "." + method.getNameAsString()
                            )
                    );

                    log.info("Method queued: {}.{}",
                            clazz.getNameAsString(),
                            method.getNameAsString());
                }
            }

            // ❌ FIX IMPORTANT:
            // DO NOT mark file COMPLETED here
            // AI + writing still not done

            jobFileService.updateStatus(jobFile.getId(), JobStatus.PROCESSING);

        } catch (Exception e) {

            log.error("Parsing failed", e);

            jobFileService.updateStatus(jobFile.getId(), JobStatus.FAILED);
        }
    }
}