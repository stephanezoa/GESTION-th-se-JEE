package com.thesis.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "defense_sessions")
@Data
@NoArgsConstructor
public class DefenseSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateDefense;

    private LocalTime heureDebut;

    private LocalTime heureFin;

    private String salle;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PLANNED;

    private String remarques;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thesis_id", nullable = false)
    private Thesis thesis;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "defense_jury", joinColumns = @JoinColumn(name = "defense_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<User> juryMembers = new ArrayList<>();

    public enum Status {
        PLANNED, CONFIRMED, COMPLETED, CANCELLED
    }
}
