package com.mangelos.mangelos_api.service;

import com.mangelos.mangelos_api.model.User;
import com.mangelos.mangelos_api.model.Cart; 
import com.mangelos.mangelos_api.repository.UserRepository;
import com.mangelos.mangelos_api.repository.CartRepository; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; 

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository; 

    @Autowired
    private PasswordEncoder passwordEncoder;

    

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return Optional.ofNullable(userRepository.findByEmail(email));
    }

    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public Optional<User> updateUser(Long id, User userDetails) {
        return userRepository.findById(id)
                .map(existingUser -> {
                    existingUser.setNombre(userDetails.getNombre());
                    existingUser.setEmail(userDetails.getEmail());
                    existingUser.setRol(userDetails.getRol());
                    existingUser.setEstado(userDetails.getEstado());
                    
                    if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                        existingUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
                    }
                    
                    return userRepository.save(existingUser);
                })
                ; 
    }

  
    @Transactional
    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            
            Optional<Cart> userCart = cartRepository.findByUserId(id);
            
            
            userCart.ifPresent(cart -> cartRepository.delete(cart));

            
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }
}