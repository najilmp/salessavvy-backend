package com.example.demo.repositories;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entities.CartItem;
import com.example.demo.entities.Product;
import com.example.demo.entities.Users;

public interface CartRepository extends JpaRepository<CartItem, Integer> {

    @Query("SELECT c FROM CartItem c WHERE c.user.user_id = :user_id AND c.product.productId = :productId")
    Optional<CartItem> findByUserAndProduct(int user_id, int productId);
 
    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c WHERE c.user.user_id = :user_id")
    int countTotalItems(int user_id);
   
    @Query("SELECT c FROM CartItem c WHERE c.user.user_id = :userId")
    List<CartItem> findByUserId(@Param("userId") Integer userId);

}
