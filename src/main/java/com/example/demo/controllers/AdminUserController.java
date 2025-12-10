package com.example.demo.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entities.Users;
import com.example.demo.services.AdminUserService;

@RestController
@RequestMapping("admin/user")
public class AdminUserController {

	private final AdminUserService adminUserService;

	@Autowired
	public AdminUserController(AdminUserService adminUserService) {
		this.adminUserService = adminUserService;
	}
	
	@PutMapping("/modify")
	public ResponseEntity<?> modifyUser(@RequestBody Map<String, Object> requestBody) {
		try {
			System.out.println("aaa");
			Integer userId = Integer.parseInt(requestBody.get("userId").toString());
			String username = (String) requestBody.get("username");
			String email = (String) requestBody.get("email");
			String role = ((String) requestBody.get("role")).toUpperCase();
			Users updatedUser = adminUserService.modifyUser(userId, username, email, role);
			System.out.println("bbb");
			Map<String, Object> response = new HashMap<>();
			response.put("userId", updatedUser.getUser_id());
			response.put("username", updatedUser.getUsername());
			response.put("email", updatedUser.getEmail());
			response.put("role", updatedUser.getRole().name());
			response.put("created_at", updatedUser.getCreated_at());
			response.put("updated_at", updatedUser.getUpdated_at());
			System.out.println("ccc");
			return ResponseEntity.status(HttpStatus.OK).body(response);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
		}
	}
	
	@GetMapping("getbyid")
	public ResponseEntity<?> getUserById(@RequestParam Integer userId) {
		try {
			Users user = adminUserService.getUserById(userId);
			return ResponseEntity.status(HttpStatus.OK).body(user);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
}
