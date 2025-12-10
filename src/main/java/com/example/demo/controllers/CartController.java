package com.example.demo.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entities.Users;
import com.example.demo.services.CartService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> req,
                                       HttpServletRequest request) {

        Users user = (Users) request.getAttribute("authenticatedUser");

        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            Integer productId = ((Number) req.get("productId")).intValue();
            Integer quantity = ((Number) req.get("quantity")).intValue();

            cartService.addToCart(user, productId, quantity);
            return ResponseEntity.ok(Map.of("message", "Added to cart successfully"));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/count")
    public ResponseEntity<?> cartCount(HttpServletRequest request) {

        Users user = (Users) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        int count = cartService.cartCount(user);
        return ResponseEntity.ok(Map.of("count", count));
    }

    
    @GetMapping("/items")
    public ResponseEntity<?> getCartItems(HttpServletRequest request) {

        Users user = (Users) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        return ResponseEntity.ok(cartService.listCartItems(user));
    }



    @PutMapping("/update")
    public ResponseEntity<?> updateQuantity(@RequestBody Map<String, Object> req,
                                            HttpServletRequest request) {

        Users user = (Users) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            Integer cartId = ((Number) req.get("cartId")).intValue();
            Integer quantity = ((Number) req.get("quantity")).intValue();

            cartService.updateCartQuantity(user, cartId, quantity);
            return ResponseEntity.ok(Map.of("message", "Quantity updated"));

        } catch (Exception e) {
        	System.out.println(e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteCartItem(@RequestBody Map<String, Integer> req, HttpServletRequest request) {
        Users authenticatedUser = (Users) request.getAttribute("authenticatedUser");
        if (authenticatedUser == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Integer cartId = req.get("cartId");
        try {
            cartService.deleteCartItem(authenticatedUser, cartId);
            return ResponseEntity.ok(Map.of("message", "Item removed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

}
