package com.mangelos.mangelos_api.controller;

import com.mangelos.mangelos_api.model.Order;
import com.mangelos.mangelos_api.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Órdenes / Boletas", description = "Gestión de compras y boletas")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    @Autowired
    private OrderService orderService;

    private String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }

    @Operation(summary = "Generar boleta (Checkout)", description = "Convierte el carrito actual en una orden de compra.")
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout() {
        try {
            String email = getCurrentUserEmail();
            Order order = orderService.createOrderFromCart(email);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    
    @Operation(summary = "Obtener mis compras", description = "Lista el historial de compras del usuario actual.")
    @GetMapping("/my-history")
    public ResponseEntity<List<Order>> getMyOrders() {
        String email = getCurrentUserEmail();
        List<Order> orders = orderService.getUserOrders(email);
        return ResponseEntity.ok(orders);
    }
    

    @Operation(summary = "Obtener todas las ventas (Admin)", description = "Lista todas las órdenes del sistema.")
    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
}