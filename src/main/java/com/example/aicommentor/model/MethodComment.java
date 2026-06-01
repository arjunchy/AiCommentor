package com.example.aicommentor.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "method_comment")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MethodComment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "file_method_id", nullable = false)
    private FileMethod fileMethod;

    private String expressionHash;

    @Column(columnDefinition = "TEXT")
    private String commentContent;

}
