package com.example.aicommentor.model;

import com.example.aicommentor.dto.JobStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "file_methods")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileMethod {

    @Id
    private String id;

    @PrePersist
    public void generateId() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_file_id", nullable = false)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private JobFile jobFile;

    @Column(nullable = false)
    private String methodName;

    @Column(nullable = false, unique = true)
    private String methodHash;

    @Enumerated(EnumType.STRING)
    private JobStatus jobStatus;

    @OneToMany(mappedBy = "fileMethod", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MethodComment> comments;

}