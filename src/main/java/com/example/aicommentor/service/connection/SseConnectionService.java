package com.example.aicommentor.service.connection;

import com.example.aicommentor.dto.JobStatus;
import com.example.aicommentor.dto.JobUpdate;
import com.example.aicommentor.event.ProjectJobQueueEvent;
import com.example.aicommentor.service.projectjob.ProjectJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseConnectionService implements ConnectionService {

    private static final int CONNECTION_TIMEOUT_IN_MINUTES = 10;

    private final ProjectJobService projectJobService;
    private final ApplicationEventPublisher eventPublisher;

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    @Override
    public JobUpdate open(String path) {

        final var projectJob = projectJobService.create(path);
        final var jobId = projectJob.getId();

        var emitter = new SseEmitter(
                Duration.ofMinutes(CONNECTION_TIMEOUT_IN_MINUTES).toMillis()
        );

        emitters.put(jobId, emitter);

        emitter.onCompletion(() -> cleanup(jobId));
        emitter.onTimeout(() -> {
            emitter.complete();
            cleanup(jobId);
        });
        emitter.onError(ex -> cleanup(jobId));

        try {
            emitter.send("Job created: " + jobId);
        } catch (Exception e) {
            emitter.completeWithError(e);
            cleanup(jobId);
        }

        var message = "Project %s for auto comment generation"
                .formatted(Path.of(path).getFileName());

        eventPublisher.publishEvent(new ProjectJobQueueEvent(jobId, message));

        return JobUpdate.info(jobId, projectJob.getJobStatus(), message);
    }

    @Override
    public SseEmitter get(String jobId) {
        return Optional.ofNullable(emitters.get(jobId))
                .orElseThrow(() ->
                        new NoSuchElementException("No connection found for jobId: " + jobId)
                );
    }

    @Override
    public void emit(String jobId, JobStatus status, String message) {

        SseEmitter emitter = emitters.get(jobId);

        if (emitter == null) {
            log.warn("No active SSE connection for jobId {}", jobId);
            return;
        }

        try {
            emitter.send(JobUpdate.info(jobId, status, message));
        } catch (Exception e) {
            emitter.completeWithError(e);
            cleanup(jobId);
        }
    }

    private void cleanup(String jobId) {
        emitters.remove(jobId);
        log.info("Cleaned up SSE connection for jobId {}", jobId);
    }
}