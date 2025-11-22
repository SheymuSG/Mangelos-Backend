package com.mangelos.mangelos_api.model;

import jakarta.persistence.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;  
import jakarta.validation.constraints.Positive; 
import jakarta.validation.constraints.PositiveOrZero; 
import jakarta.validation.constraints.Size;    

import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del producto no puede estar vacío") 
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(nullable = false)
    private String name;

    @Size(max = 500, message = "La descripción no puede exceder los 500 caracteres")
    private String description; 

    @NotNull(message = "El precio no puede ser nulo")
    @Positive(message = "El precio debe ser un valor positivo") 
    @Column(nullable = false)
    private Double price;

    @NotNull(message = "El stock no puede ser nulo")
    @PositiveOrZero(message = "El stock no puede ser negativo") 
    @Column(nullable = false)
    private Integer stock;

    @Size(max = 50, message = "La categoría no puede exceder los 50 caracteres")
    private String category; 

   
    
    @Size(max = 2048, message = "La URL de la imagen es demasiado larga")
    @Column(name = "image_url")
    private String imageUrl;

    
    private String status = "activo";

    @Column(name = "creation_date", updatable = false)
    private LocalDateTime creationDate;

    @PrePersist
    protected void onCreate() {
        this.creationDate = LocalDateTime.now();
    }
}