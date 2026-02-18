package com.thesis.repository;

import com.thesis.entity.DirectorAssignment;
import com.thesis.entity.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@Stateless
public class DirectorAssignmentRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public DirectorAssignment save(DirectorAssignment assignment) {
        if (assignment.getId() == null) {
            em.persist(assignment);
            return assignment;
        }
        return em.merge(assignment);
    }

    public Optional<DirectorAssignment> findActiveByThesisId(Long thesisId) {
        return em.createQuery(
                "SELECT a FROM DirectorAssignment a WHERE a.thesis.id = :thesisId AND a.status = :status",
                DirectorAssignment.class)
                .setParameter("thesisId", thesisId)
                .setParameter("status", DirectorAssignment.Status.ACTIVE)
                .getResultStream()
                .findFirst();
    }

    public List<DirectorAssignment> findByDirector(User director) {
        return em.createQuery(
                "SELECT a FROM DirectorAssignment a WHERE a.director = :director ORDER BY a.assignedAt DESC",
                DirectorAssignment.class)
                .setParameter("director", director)
                .getResultList();
    }
}
