
package com.mangelos.mangelos_api.repository;

import com.mangelos.mangelos_api.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
}