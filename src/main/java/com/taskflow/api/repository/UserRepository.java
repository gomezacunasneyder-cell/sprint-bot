package com.taskflow.api.repository;

import com.taskflow.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // SELECT COUNT(*) > 0 FROM users WHERE username = ?  -> para no registrar dos veces el mismo usuario
    boolean existsByUsername(String username);

    // SELECT * FROM users WHERE username = ?  -> para buscar al usuario en el login
    Optional<User> findByUsername(String username);
}
