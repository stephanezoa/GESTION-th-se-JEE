package com.thesis.service;

import com.thesis.entity.User;
import com.thesis.repository.UserRepository;
import com.thesis.security.JwtUtil;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Stateless
public class AuthService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private JwtUtil jwtUtil;

    public User register(String nom, String prenom, String email, String password, User.Role role) {
        // Vérifier si l'email existe déjà
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Un compte avec cet email existe déjà");
        }

        User user = new User();
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setEmail(email);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole(role);

        return userRepository.save(user);
    }

    public Map<String, Object> login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect");
        }

        User user = userOpt.get();

        if (!BCrypt.checkpw(password, user.getPassword())) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect");
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException("Compte désactivé. Contactez l'administrateur.");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("nom", user.getNom());
        result.put("prenom", user.getPrenom());
        result.put("email", user.getEmail());
        result.put("role", user.getRole().name());

        return result;
    }
}
