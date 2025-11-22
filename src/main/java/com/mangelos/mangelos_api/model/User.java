package com.mangelos.mangelos_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;    
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El email no puede estar vacío")
    @Email(message = "El formato del email no es válido") 
    @Size(max = 100, message = "El email no puede exceder los 100 caracteres")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") 
   
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "El rol no puede estar vacío")
    
    @Column(nullable = false)
    private String rol = "cliente";

    @NotBlank(message = "El estado no puede estar vacío")

    @Column(nullable = false)
    private String estado = "activo";

    @Column(name = "creation_date", updatable = false)
    private LocalDateTime creationDate;

    @PrePersist
    protected void onCreate() {
        this.creationDate = LocalDateTime.now();
    }
}