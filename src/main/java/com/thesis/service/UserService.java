package com.thesis.service;

import com.thesis.entity.User;
import com.thesis.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.util.List;

@Stateless
public class UserService {

    @Inject
    private AuthService authService;

    @Inject
    private UserRepository userRepository;

    public User register(String nom, String prenom, String email, String password, User.Role role) {
        return authService.register(nom, prenom, email, password, role);
    }

    public List<User> getUsersByRole(User.Role role) {
        return role == null ? userRepository.findAll() : userRepository.findByRole(role);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
    }

    public void deactivate(Long id) {
        userRepository.delete(id);
    }
}
