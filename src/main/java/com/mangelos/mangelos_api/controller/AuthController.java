package com.mangelos.mangelos_api.controller;

import com.mangelos.mangelos_api.model.AuthResponse;
import com.mangelos.mangelos_api.model.LoginRequest;
import com.mangelos.mangelos_api.model.User;
import com.mangelos.mangelos_api.repository.UserRepository;
import com.mangelos.mangelos_api.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Autenticación", description = "Endpoints para el inicio de sesión")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "Iniciar sesión", description = "Valida credenciales y devuelve un token JWT.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login exitoso, devuelve token", content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "401", description = "Credenciales incorrectas", content = @Content) 
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        
        System.out.println(">>> Intento de login recibido para: " + loginRequest.getEmail());

        User user = userRepository.findByEmail(loginRequest.getEmail());

        if (user != null) {
            
            boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            
            
            if (passwordMatches) {
                System.out.println(">>> LOGIN EXITOSO para: " + user.getEmail());
                
                
                final String token = jwtUtil.generateToken(
                    user.getEmail(), 
                    user.getRol(), 
                    user.getNombre()
                );
                
                return ResponseEntity.ok(new AuthResponse(token));

            } else {
                System.out.println(">>> LOGIN FALLIDO (Contraseña no coincide) para: " + loginRequest.getEmail()); 
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas");
            }
        } else {
            System.out.println(">>> LOGIN FALLIDO (Usuario no encontrado) para: " + loginRequest.getEmail()); 
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
        }
    }
}