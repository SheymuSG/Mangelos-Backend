package com.mangelos.mangelos_api.repository;

import com.mangelos.mangelos_api.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUserEmail(String email);
}