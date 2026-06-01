package com.example.aicommentor.service.git;

import com.example.aicommentor.event.GitEnvPreparedEvent;
import com.example.aicommentor.service.projectjob.ProjectJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.Git;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@RequiredArgsConstructor
@Slf4j
public class JGitService {

    private static final String BRANCH_NAME = "AI_COMMENTOR_BRANCH";

    private final ProjectJobService projectJobService;
    private final ApplicationEventPublisher eventPublisher;

    public void prepareGitEnv(String jobId) {

        var job = projectJobService.get(jobId);
        File dir = new File(job.getFolderPath());

        GitEnvPreparedEvent event;

        try (Git git = openOrInit(dir)) {

            // STEP 1: add files
            git.add().addFilepattern(".").call();

            // STEP 2: commit FIRST (IMPORTANT - creates HEAD)
            git.commit()
                    .setMessage("Initial commit by AI Commentor")
                    .setAllowEmpty(true)
                    .call();

            // STEP 3: now branch operations are safe
            if (!branchExists(git)) {
                git.checkout()
                        .setCreateBranch(true)
                        .setName(BRANCH_NAME)
                        .call();
            } else {
                git.checkout()
                        .setName(BRANCH_NAME)
                        .call();
            }

            event = new GitEnvPreparedEvent(
                    jobId,
                    "Git environment ready on branch " + BRANCH_NAME
            );

            log.info("Git setup success for {}", jobId);

        } catch (Exception e) {

            log.error("Git setup failed", e);

            event = new GitEnvPreparedEvent(
                    jobId,
                    "Failed to prepare Git environment: " + e.getMessage()
            );
        }

        eventPublisher.publishEvent(event);
    }

    // ---------------- helpers ----------------

    private Git openOrInit(File dir) throws Exception {
        if (new File(dir, ".git").exists()) {
            log.info("Opening existing repo {}", dir);
            return Git.open(dir);
        }

        log.info("Initializing new repo {}", dir);
        return Git.init().setDirectory(dir).call();
    }

    private boolean branchExists(Git git) throws Exception {
        return git.branchList().call().stream()
                .anyMatch(ref -> ref.getName().equals("refs/heads/" + BRANCH_NAME));
    }
}