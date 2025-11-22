package com.mangelos.mangelos_api.controller;

import com.mangelos.mangelos_api.model.User;
import com.mangelos.mangelos_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Usuarios", description = "Endpoints para la gestión de usuarios")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "Obtener todos los usuarios")
    @GetMapping
    public List<User> getAllUsers() {
        List<User> users = userService.getAllUsers();
        users.forEach(user -> user.setPassword(null));
        return users;
    }

    @Operation(summary = "Obtener un usuario por ID")
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id) {
        Optional<User> userOpt = userService.getUserById(id);
        userOpt.ifPresent(user -> user.setPassword(null)); 
        return userOpt.map(ResponseEntity::ok)
                      .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear un nuevo usuario")
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody User user) {
        try {
            if (userService.getUserByEmail(user.getEmail()).isPresent()) {
                 return new ResponseEntity<>(Map.of("email", "El email ya está registrado"), HttpStatus.BAD_REQUEST);
            }
            User newUser = userService.createUser(user);
            newUser.setPassword(null); 
            return new ResponseEntity<>(newUser, HttpStatus.CREATED);
        } catch(Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR); 
        }
    }

    @Operation(summary = "Actualizar un usuario existente")
    @PutMapping("/{id}")
    
    public ResponseEntity<?> updateUser(@PathVariable("id") Long id, @RequestBody User userDetails) {
        try {
           
            Optional<User> userByEmail = userService.getUserByEmail(userDetails.getEmail());
            if (userByEmail.isPresent() && !userByEmail.get().getId().equals(id)) {
                 return new ResponseEntity<>(Map.of("email", "El email ya está en uso por otro usuario"), HttpStatus.BAD_REQUEST);
            }

            Optional<User> updatedUserOpt = userService.updateUser(id, userDetails);
            
            if (updatedUserOpt.isEmpty()) {
                return new ResponseEntity<>(Map.of("error", "Usuario no encontrado"), HttpStatus.NOT_FOUND); 
            }

            User updatedUser = updatedUserOpt.get();
            updatedUser.setPassword(null); 
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Eliminar un usuario por ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteUser(@PathVariable("id") Long id) {
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}