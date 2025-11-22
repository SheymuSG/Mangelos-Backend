package com.mangelos.mangelos_api.service;

import com.mangelos.mangelos_api.model.*;
import com.mangelos.mangelos_api.repository.CartRepository;
import com.mangelos.mangelos_api.repository.OrderRepository;
import com.mangelos.mangelos_api.repository.ProductRepository;
import com.mangelos.mangelos_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Order createOrderFromCart(String userEmail) {
       
        User user = userRepository.findByEmail(userEmail);
        if (user == null) throw new RuntimeException("Usuario no encontrado");

        
        Cart cart = cartRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));
        
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

       
        Order order = new Order();
        order.setUser(user);
        order.setTotal(cart.getTotalPrice());
        order.setDate(LocalDateTime.now());
        order.setStatus("GENERADA");

        
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

           
            if (product.getStock() < cartItem.getQuantity()) {
                 throw new RuntimeException("Stock insuficiente para el producto: " + product.getName());
            }

            
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            
            orderItems.add(orderItem);
        }
        
        order.setItems(orderItems);

        
        Order savedOrder = orderRepository.save(order);

       
        cart.getItems().clear();
        cartRepository.save(cart);

        return savedOrder;
    }
    
    
    public List<Order> getUserOrders(String userEmail) {
        return orderRepository.findByUserEmail(userEmail);
    }

    
    public List<Order> getAllOrders() {
        return orderRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "date"));
    }
}