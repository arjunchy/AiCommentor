package com.example.aicommentor.model;

import com.example.aicommentor.dto.JobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String folderPath;

    @Enumerated(EnumType.STRING)
    private JobStatus jobStatus;

    private Instant createdAt;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
    private List<JobFile> jobFiles;
}
