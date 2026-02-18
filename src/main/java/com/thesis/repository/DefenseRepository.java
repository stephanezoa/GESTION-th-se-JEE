package com.thesis.repository;

import com.thesis.entity.DefenseSession;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Stateless
public class DefenseRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public DefenseSession save(DefenseSession session) {
        if (session.getId() == null) {
            em.persist(session);
            return session;
        }
        return em.merge(session);
    }

    public Optional<DefenseSession> findById(Long id) {
        return Optional.ofNullable(em.find(DefenseSession.class, id));
    }

    public List<DefenseSession> findAll() {
        return em.createQuery("SELECT d FROM DefenseSession d ORDER BY d.dateDefense ASC", DefenseSession.class)
                .getResultList();
    }

    public List<DefenseSession> findByDate(LocalDate date) {
        return em.createQuery("SELECT d FROM DefenseSession d WHERE d.dateDefense = :date", DefenseSession.class)
                .setParameter("date", date)
                .getResultList();
    }

    public List<DefenseSession> findUpcoming() {
        return em
                .createQuery("SELECT d FROM DefenseSession d WHERE d.dateDefense >= :today ORDER BY d.dateDefense ASC",
                        DefenseSession.class)
                .setParameter("today", LocalDate.now())
                .getResultList();
    }

    public void delete(Long id) {
        findById(id).ifPresent(em::remove);
    }

    public long countAll() {
        return em.createQuery("SELECT COUNT(d) FROM DefenseSession d", Long.class)
                .getSingleResult();
    }

    public long countUpcoming() {
        return em.createQuery("SELECT COUNT(d) FROM DefenseSession d WHERE d.dateDefense >= :today", Long.class)
                .setParameter("today", LocalDate.now())
                .getSingleResult();
    }
}
