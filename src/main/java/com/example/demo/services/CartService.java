package com.example.demo.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entities.CartItem;
import com.example.demo.entities.Product;
import com.example.demo.entities.ProductImage;
import com.example.demo.entities.Users;
import com.example.demo.repositories.CartRepository;
import com.example.demo.repositories.ProductImageRepository;
import com.example.demo.repositories.ProductRepository;

import jakarta.transaction.Transactional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;


    @Transactional
    public void addToCart(Users user, Integer productId, int quantity) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int stock = product.getStock();

        if (stock <= 0) {
            throw new RuntimeException("Out of stock");
        }

        if (quantity > stock) {
            throw new RuntimeException("Only " + stock + " items available");
        }

        // Get existing cart item for same user + product
        Optional<CartItem> existingOpt = cartRepository.findByUserAndProduct(user.getUser_id(), product.getProductId());

        if (existingOpt.isPresent()) {
            CartItem existingItem = existingOpt.get();
            int newQty = existingItem.getQuantity() + quantity;

            if (newQty > stock) {
                throw new RuntimeException("Only " + stock + " items available");
            }

            existingItem.setQuantity(newQty);
            cartRepository.save(existingItem);

        } else {
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartRepository.save(newItem);
        }
    }


    public int cartCount(Users user) {
        return cartRepository.countTotalItems(user.getUser_id());
    }


    public List<Map<String, Object>> listCartItems(Users user) {

        List<CartItem> items = cartRepository.findByUserId(user.getUser_id());
        List<Map<String, Object>> result = new ArrayList<>();

        for (CartItem item : items) {
            Product product = item.getProduct();

            List<ProductImage> images =
                    productImageRepository.findByProduct_ProductId(product.getProductId());

            Map<String, Object> map = new HashMap<>();
            map.put("cartId", item.getId());
            map.put("productId", product.getProductId());
            map.put("name", product.getName());
            map.put("price", product.getPrice());
            map.put("quantity", item.getQuantity());
            map.put("images", images);

            result.add(map);
        }

        return result;
    }



    @Transactional
    public void updateCartQuantity(Users user, Integer cartId, Integer quantity) {

        CartItem item = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        // Security check
        if (!item.getUser().getUser_id().equals(user.getUser_id())) {
            throw new RuntimeException("Unauthorized access");
        }

        Product product = item.getProduct();
        int stock = product.getStock();

        if (quantity > stock) {
            throw new RuntimeException("Insufficient stock.");
        }

        
        if (quantity <= 0) {
            cartRepository.delete(item);
            return;
        }

        item.setQuantity(quantity);
        cartRepository.save(item);
    }
    
    @Transactional
    public void deleteCartItem(Users user, Integer cartId) {
        CartItem item = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getUser().getUser_id().equals(user.getUser_id())) {
            throw new RuntimeException("Unauthorized access");
        }

        cartRepository.delete(item);
    }

}
