package com.example.demo.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.JWTToken;
import com.example.demo.entities.Role;
import com.example.demo.entities.Users;
import com.example.demo.repositories.JWTTokenRepository;
import com.example.demo.repositories.UsersRepository;

@Service
public class AdminUserService {

	private final UsersRepository usersRepository;
	private final JWTTokenRepository jwtTokenRepository;
	
	@Autowired
	public AdminUserService(UsersRepository usersRepository, JWTTokenRepository jwtTokenRepository) {
		this.usersRepository = usersRepository;
		this.jwtTokenRepository = jwtTokenRepository;
	}
	
	@Transactional
	public Users modifyUser(Integer userId, String username, String email, String role) {
		System.out.println("ooo");
		Optional<Users> userOptional = usersRepository.findById(userId);
		if (!userOptional.isPresent()) {
			throw new IllegalArgumentException("User not found");
		}
		System.out.println("ddd");
		Users existingUser = userOptional.get();
		System.out.println("xxx");
		if (username != null && !username.isEmpty()) {
			existingUser.setUsername(username);
		}
		System.out.println("vvv");
		if (email != null && !email.isEmpty()) {
			existingUser.setEmail(email);
		}
		System.out.println("nnn");
		System.out.println(role);
		if (role != null && !role.isEmpty()) {
			try {
			existingUser.setRole(Role.valueOf(role.toUpperCase()));
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("Invalid role: " + role);
			}
		}
		
		System.out.println("eee");
		
		Users updated = usersRepository.save(existingUser);
		
		System.out.println("fff");
		
		int deleted =  jwtTokenRepository.deleteTokensByUserId(userId);
		System.out.println("Deleted JWT tokens: " + deleted);
		return updated;
	}
	
	public Users getUserById(Integer userId) {
		return usersRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
	}
	
}
