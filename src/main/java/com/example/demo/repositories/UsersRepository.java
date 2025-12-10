package com.example.demo.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entities.Users;
import java.util.List;


@Repository
public interface UsersRepository extends JpaRepository<Users, Integer>{
	Optional<Users> findByEmail(String email);
	Optional<Users> findByUsername(String username);
}