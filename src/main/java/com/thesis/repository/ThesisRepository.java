package com.thesis.repository;

import com.thesis.entity.Thesis;
import com.thesis.entity.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@Stateless
public class ThesisRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public Thesis save(Thesis thesis) {
        if (thesis.getId() == null) {
            em.persist(thesis);
            return thesis;
        }
        return em.merge(thesis);
    }

    public Optional<Thesis> findById(Long id) {
        return Optional.ofNullable(em.find(Thesis.class, id));
    }

    public List<Thesis> findAll() {
        return em.createQuery("SELECT t FROM Thesis t ORDER BY t.createdAt DESC", Thesis.class)
                .getResultList();
    }

    public List<Thesis> findByStudent(User student) {
        return em
                .createQuery("SELECT t FROM Thesis t WHERE t.student = :student ORDER BY t.createdAt DESC",
                        Thesis.class)
                .setParameter("student", student)
                .getResultList();
    }

    public List<Thesis> findByDirector(User director) {
        return em
                .createQuery("SELECT t FROM Thesis t WHERE t.director = :director ORDER BY t.createdAt DESC",
                        Thesis.class)
                .setParameter("director", director)
                .getResultList();
    }

    public List<Thesis> findByStatus(Thesis.Status status) {
        return em.createQuery("SELECT t FROM Thesis t WHERE t.status = :status ORDER BY t.createdAt DESC", Thesis.class)
                .setParameter("status", status)
                .getResultList();
    }

    public List<Thesis> search(String keyword) {
        String kw = "%" + keyword.toLowerCase() + "%";
        return em.createQuery(
                "SELECT t FROM Thesis t WHERE " +
                        "LOWER(t.titre) LIKE :kw OR LOWER(t.resume) LIKE :kw OR LOWER(t.motsCles) LIKE :kw OR LOWER(t.domaine) LIKE :kw",
                Thesis.class)
                .setParameter("kw", kw)
                .getResultList();
    }

    public List<Thesis> findArchived() {
        return em.createQuery(
                "SELECT t FROM Thesis t WHERE t.status = 'ARCHIVED' OR t.status = 'APPROVED' ORDER BY t.annee DESC",
                Thesis.class)
                .getResultList();
    }

    public void delete(Long id) {
        findById(id).ifPresent(em::remove);
    }

    public long countAll() {
        return em.createQuery("SELECT COUNT(t) FROM Thesis t", Long.class)
                .getSingleResult();
    }

    public long countByStatus(Thesis.Status status) {
        return em.createQuery("SELECT COUNT(t) FROM Thesis t WHERE t.status = :status", Long.class)
                .setParameter("status", status)
                .getSingleResult();
    }
}
