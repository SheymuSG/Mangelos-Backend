package com.mangelos.mangelos_api.service;

import com.mangelos.mangelos_api.model.Cart;
import com.mangelos.mangelos_api.model.CartItem;
import com.mangelos.mangelos_api.model.Product;
import com.mangelos.mangelos_api.model.User;
import com.mangelos.mangelos_api.repository.CartRepository;
import com.mangelos.mangelos_api.repository.ProductRepository;
import com.mangelos.mangelos_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    public Cart getCartByUserEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) throw new RuntimeException("Usuario no encontrado");
        
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    @Transactional
    public Cart addToCart(String userEmail, Long productId, int quantity) {
        Cart cart = getCartByUserEmail(userEmail);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        
        if (product.getStock() < quantity) {
            throw new RuntimeException("Stock insuficiente. Solo quedan " + product.getStock() + " unidades.");
        }

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newTotal = item.getQuantity() + quantity;
            
            if (product.getStock() < newTotal) {
                throw new RuntimeException("Stock insuficiente. No puedes tener más de " + product.getStock() + " unidades.");
            }
            item.setQuantity(newTotal);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setCart(cart);
            cart.getItems().add(newItem);
        }

        return cartRepository.save(cart);
    }

    
    @Transactional
    public Cart updateItemQuantity(String userEmail, Long productId, int newQuantity) {
        Cart cart = getCartByUserEmail(userEmail);

        
        if (newQuantity <= 0) {
            return removeFromCart(userEmail, productId);
        }

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Producto no está en el carrito"));

       
        if (item.getProduct().getStock() < newQuantity) {
            throw new RuntimeException("Stock insuficiente. Solo quedan " + item.getProduct().getStock() + " unidades.");
        }

        item.setQuantity(newQuantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeFromCart(String userEmail, Long productId) {
        Cart cart = getCartByUserEmail(userEmail);
        cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
        return cartRepository.save(cart);
    }
    
    @Transactional
    public void clearCart(String userEmail) {
        Cart cart = getCartByUserEmail(userEmail);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}