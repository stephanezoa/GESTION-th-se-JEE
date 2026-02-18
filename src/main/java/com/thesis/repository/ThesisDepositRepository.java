package com.thesis.repository;

import com.thesis.entity.ThesisDeposit;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class ThesisDepositRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public ThesisDeposit save(ThesisDeposit deposit) {
        if (deposit.getId() == null) {
            em.persist(deposit);
            return deposit;
        }
        return em.merge(deposit);
    }

    public List<ThesisDeposit> findByThesisId(Long thesisId) {
        return em.createQuery(
                "SELECT d FROM ThesisDeposit d WHERE d.thesis.id = :thesisId ORDER BY d.submittedAt DESC",
                ThesisDeposit.class)
                .setParameter("thesisId", thesisId)
                .getResultList();
    }
}
