package com.taskflow.api.config;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Sesión 5.1: al arrancar la app prepara los usuarios de prueba (solo si no existen):
//   admin / admin123 -> ADMIN   (el de la guía, consigna 3)
//   dev   / dev123   -> DEV
//   user  / user123  -> USER    (debe ser denegado con 403)
// Además, a los usuarios creados antes de existir los roles les asigna USER.
@Component
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public AdminUserInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        createOrFix("admin", "admin123", Role.ADMIN);
        createOrFix("dev", "dev123", Role.DEV);
        createOrFix("user", "user123", Role.USER);

        for (User user : userRepository.findAll()) {
            if (user.getRole() == null) {
                user.setRole(Role.USER);
                userRepository.save(user);
            }
        }
    }

    private void createOrFix(String username, String password, Role role) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            userRepository.save(new User(username, password, role));
        } else if (user.getRole() != role) {
            user.setRole(role);
            userRepository.save(user);
        }
    }
}
