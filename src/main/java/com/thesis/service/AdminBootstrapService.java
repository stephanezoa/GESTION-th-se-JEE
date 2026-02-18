package com.thesis.service;

import com.thesis.entity.User;
import com.thesis.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

@Singleton
@Startup
public class AdminBootstrapService {

    @Inject
    private UserRepository userRepository;

    @PostConstruct
    public void init() {
        if (userRepository.countByRole(User.Role.ADMIN) > 0) {
            return;
        }

        User admin = new User();
        admin.setNom("System");
        admin.setPrenom("Admin");
        admin.setEmail("admin@thesis.local");
        admin.setPassword(BCrypt.hashpw("Admin123!", BCrypt.gensalt()));
        admin.setRole(User.Role.ADMIN);
        admin.setActive(true);

        userRepository.save(admin);
        System.out.println("[BOOTSTRAP] Admin créé: admin@thesis.local / Admin123!");
    }
}
