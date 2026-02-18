package com.thesis.repository;

import com.thesis.entity.PlagiarismReport;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;

@Stateless
public class PlagiarismReportRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public PlagiarismReport save(PlagiarismReport report) {
        if (report.getId() == null) {
            em.persist(report);
            return report;
        }
        return em.merge(report);
    }

    public Optional<PlagiarismReport> findById(Long id) {
        return Optional.ofNullable(em.find(PlagiarismReport.class, id));
    }

    public Optional<PlagiarismReport> findByThesisId(Long thesisId) {
        return em.createQuery(
                "SELECT p FROM PlagiarismReport p WHERE p.thesis.id = :thesisId",
                PlagiarismReport.class)
                .setParameter("thesisId", thesisId)
                .getResultStream()
                .findFirst();
    }
}
