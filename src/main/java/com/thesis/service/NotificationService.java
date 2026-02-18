package com.thesis.service;

import com.thesis.entity.Notification;
import com.thesis.entity.User;
import com.thesis.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class NotificationService {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    @Inject
    private UserRepository userRepository;

    public void notifyUser(User user, String message, Notification.Type type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setType(type);
        em.persist(notification);
    }

    public void notifyAdmins(String message, Notification.Type type) {
        List<User> admins = userRepository.findByRole(User.Role.ADMIN);
        for (User admin : admins) {
            notifyUser(admin, message, type);
        }
    }

    public List<Notification> getUserNotifications(Long userId) {
        return em.createQuery(
                "SELECT n FROM Notification n WHERE n.user.id = :userId ORDER BY n.createdAt DESC",
                Notification.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public void markAsRead(Long notificationId) {
        Notification n = em.find(Notification.class, notificationId);
        if (n != null) {
            n.setRead(true);
            em.merge(n);
        }
    }

    public long countUnread(Long userId) {
        return em.createQuery(
                "SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.read = false",
                Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
    }
}
