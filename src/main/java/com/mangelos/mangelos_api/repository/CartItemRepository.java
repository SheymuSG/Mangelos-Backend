package com.mangelos.mangelos_api.repository;

import com.mangelos.mangelos_api.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
}