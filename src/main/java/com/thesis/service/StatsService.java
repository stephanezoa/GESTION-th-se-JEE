package com.thesis.service;

import com.thesis.entity.Thesis;
import com.thesis.entity.User;
import com.thesis.repository.DefenseRepository;
import com.thesis.repository.ThesisRepository;
import com.thesis.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Map;

@Stateless
public class StatsService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private ThesisRepository thesisRepository;

    @Inject
    private DefenseRepository defenseRepository;

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public Map<String, Object> getOverview() {
        long users = userRepository.countActive();
        long students = userRepository.countByRole(User.Role.STUDENT);
        long directors = userRepository.countByRole(User.Role.DIRECTOR);
        long juries = userRepository.countByRole(User.Role.JURY);
        long admins = userRepository.countByRole(User.Role.ADMIN);

        long thesesTotal = thesisRepository.countAll();
        long thesesSubmitted = thesisRepository.countByStatus(Thesis.Status.SUBMITTED);
        long thesesUnderReview = thesisRepository.countByStatus(Thesis.Status.UNDER_REVIEW);
        long thesesApproved = thesisRepository.countByStatus(Thesis.Status.APPROVED);
        long thesesRejected = thesisRepository.countByStatus(Thesis.Status.REJECTED);
        long thesesArchived = thesisRepository.countByStatus(Thesis.Status.ARCHIVED);

        long defensesTotal = defenseRepository.countAll();
        long defensesUpcoming = defenseRepository.countUpcoming();

        long plagiarismCompleted = em.createQuery(
                "SELECT COUNT(p) FROM PlagiarismReport p WHERE p.status = 'COMPLETED'", Long.class)
                .getSingleResult();
        long plagiarismPending = em.createQuery(
                "SELECT COUNT(p) FROM PlagiarismReport p WHERE p.status IN ('PENDING', 'IN_PROGRESS')", Long.class)
                .getSingleResult();

        return Map.of(
                "users", Map.of(
                        "total", users,
                        "students", students,
                        "directors", directors,
                        "juries", juries,
                        "admins", admins),
                "theses", Map.of(
                        "total", thesesTotal,
                        "submitted", thesesSubmitted,
                        "underReview", thesesUnderReview,
                        "approved", thesesApproved,
                        "rejected", thesesRejected,
                        "archived", thesesArchived),
                "defenses", Map.of(
                        "total", defensesTotal,
                        "upcoming", defensesUpcoming),
                "plagiarism", Map.of(
                        "completed", plagiarismCompleted,
                        "pending", plagiarismPending));
    }
}
