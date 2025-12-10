package com.example.demo.controllers;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entities.Product;
import com.example.demo.services.AdminProductService;

@RestController
@RequestMapping("/admin/products")
public class AdminProductController {
	
	private final AdminProductService adminProductService;

	@Autowired
	public AdminProductController(AdminProductService adminProductService) {
		this.adminProductService = adminProductService;
	}
	
	@PostMapping("/add")
	public ResponseEntity<?> addProduct(@RequestBody Map<String, Object> requestBody) {
		try {
			String name = (String) requestBody.get("name");
			String description = (String) requestBody.get("description");
			BigDecimal price = new BigDecimal(requestBody.get("price").toString());
			Integer stock = (Integer) requestBody.get("stock");
			Integer categoryId = (Integer) requestBody.get("categoryId");
			String imageUrl = (String) requestBody.get("imageUrl");
			
			Product addedProduct = adminProductService.addProductWithImage(name, description, price, stock, categoryId, imageUrl);
			return ResponseEntity.status(HttpStatus.CREATED).body(addedProduct);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
	@DeleteMapping("/delete")
	public ResponseEntity<?> deleteProduct(@RequestBody Map<String, Object> requestBody) {
		try {
			System.out.println("iii");
			Integer productId = Integer.parseInt(requestBody.get("productId").toString());
			System.out.println(productId);
			adminProductService.deleteProduct(productId);
			return ResponseEntity.status(HttpStatus.OK).body("Product deleted successfully");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong");
		}
	}

}
