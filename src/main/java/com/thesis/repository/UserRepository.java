package com.thesis.repository;

import com.thesis.entity.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@Stateless
public class UserRepository {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    public User save(User user) {
        if (user.getId() == null) {
            em.persist(user);
            return user;
        }
        return em.merge(user);
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    public Optional<User> findByEmail(String email) {
        try {
            User user = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<User> findByRole(User.Role role) {
        return em.createQuery("SELECT u FROM User u WHERE u.role = :role AND u.active = true", User.class)
                .setParameter("role", role)
                .getResultList();
    }

    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u WHERE u.active = true ORDER BY u.nom", User.class)
                .getResultList();
    }

    public long countActive() {
        return em.createQuery("SELECT COUNT(u) FROM User u WHERE u.active = true", Long.class)
                .getSingleResult();
    }

    public long countByRole(User.Role role) {
        return em.createQuery("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.active = true", Long.class)
                .setParameter("role", role)
                .getSingleResult();
    }

    public void delete(Long id) {
        findById(id).ifPresent(u -> {
            u.setActive(false);
            em.merge(u);
        });
    }
}
