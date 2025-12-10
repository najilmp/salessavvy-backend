package com.example.demo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.JWTToken;
import java.util.List;
import java.util.Optional;


public interface JWTTokenRepository extends JpaRepository<JWTToken, Integer>{
	
	@Query("select t from JWTToken t where t.user.user_id = :userId")
	JWTToken findByUserId(@Param("userId") int userId);
	
	Optional<JWTToken> findByToken(String token);
	
	@Modifying
	@Query("DELETE FROM JWTToken t WHERE t.user.user_id = :userId")
	int deleteTokensByUserId(@Param("userId") Integer userId);




}
