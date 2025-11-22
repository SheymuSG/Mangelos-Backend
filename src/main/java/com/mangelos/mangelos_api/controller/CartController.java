package com.mangelos.mangelos_api.controller;

import com.mangelos.mangelos_api.model.Cart;
import com.mangelos.mangelos_api.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Carrito de Compras", description = "Gestión del carrito")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    @Autowired
    private CartService cartService;

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }

    @GetMapping
    public ResponseEntity<Cart> getMyCart() {
        return ResponseEntity.ok(cartService.getCartByUserEmail(getCurrentUserEmail()));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> payload) {
        try {
            Long productId = Long.valueOf(payload.get("productId").toString());
            int quantity = Integer.parseInt(payload.get("quantity").toString());
            Cart updatedCart = cartService.addToCart(getCurrentUserEmail(), productId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/update/{productId}")
    
    public ResponseEntity<?> updateQuantity(@PathVariable("productId") Long productId, @RequestBody Map<String, Integer> payload) {
        try {
            int quantity = payload.get("quantity");
            Cart updatedCart = cartService.updateItemQuantity(getCurrentUserEmail(), productId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/remove/{productId}")
    
    public ResponseEntity<?> removeFromCart(@PathVariable("productId") Long productId) {
        try {
            Cart updatedCart = cartService.removeFromCart(getCurrentUserEmail(), productId);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}