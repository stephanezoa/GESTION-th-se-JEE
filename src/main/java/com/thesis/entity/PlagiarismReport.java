package com.thesis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "plagiarism_reports")
@Data
@NoArgsConstructor
public class PlagiarismReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "similarity_score")
    private Double similarityScore;

    @Column(columnDefinition = "TEXT")
    private String details;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    @Column(name = "total_words")
    private Integer totalWords;

    @Column(name = "matched_words")
    private Integer matchedWords;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thesis_id", nullable = false)
    private Thesis thesis;

    public enum Status {
        PENDING, IN_PROGRESS, COMPLETED, FAILED
    }
}
