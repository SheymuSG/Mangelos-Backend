package com.mangelos.mangelos_api.repository;

import com.mangelos.mangelos_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepository extends JpaRepository<User, Long> {
    
    User findByEmail(String email);
}