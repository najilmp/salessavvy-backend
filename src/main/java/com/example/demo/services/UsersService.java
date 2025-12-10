package com.example.demo.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entities.Users;
import com.example.demo.repositories.UsersRepository;

@Service
public class UsersService {
	private final UsersRepository usersRepository;
	private final BCryptPasswordEncoder passwordEncoder;
	
	@Autowired
	public UsersService(UsersRepository usersRepository) {
		this.usersRepository = usersRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}

	public Users registerUser(Users user) {
		if (usersRepository.findByUsername(user.getUsername()).isPresent()) {
			throw new RuntimeException("Username is already taken.");
		}
		if (usersRepository.findByEmail(user.getEmail()).isPresent()) {
			throw new RuntimeException("Email is already registered.");
		}
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		return usersRepository.save(user);
	}
	
}
