package com.example.demo.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.Category;
import com.example.demo.entities.Product;
import com.example.demo.entities.ProductImage;
import com.example.demo.repositories.CategoryRepository;
import com.example.demo.repositories.ProductImageRepository;
import com.example.demo.repositories.ProductRepository;

@Service
public class AdminProductService {

	private final ProductRepository productRepository;
	private final ProductImageRepository productImageRepository;
	private final CategoryRepository categoryRepository;
	
	@Autowired
	public AdminProductService(ProductRepository productRepository, ProductImageRepository productImageRepository,
			CategoryRepository categoryRepository) {
		this.productRepository = productRepository;
		this.productImageRepository = productImageRepository;
		this.categoryRepository = categoryRepository;
	}
	
	public Product addProductWithImage(String name, String description, BigDecimal price, Integer stock, Integer categoryId, String imageUrl) {
		Optional<Category> category = categoryRepository.findByCategoryId(categoryId);
		if (!category.isPresent()) {
			throw new IllegalArgumentException("Invalid category ID");
		}
		
		if (imageUrl == null || imageUrl.isEmpty()) {
		    throw new IllegalArgumentException("Product image URL cannot be empty");
		}
		
		Product product = new Product();
		product.setName(name);
		product.setDescription(description);
		product.setPrice(price);
		product.setStock(stock);
		product.setCategory(category.get());
		product.setCreated_at(LocalDateTime.now());
		product.setUpdated_at(LocalDateTime.now());
		
		Product saveProduct = productRepository.save(product);
		
		ProductImage productImage = new ProductImage();
		productImage.setProduct(saveProduct);
		productImage.setImage_url(imageUrl);
		productImageRepository.save(productImage);	
		
		return saveProduct;
	}
	
	@Transactional
	public void deleteProduct(Integer productId) {
		System.out.println("eee");
		if (!productRepository.existsById(productId)) {
			System.out.println("jjj");
			throw new IllegalArgumentException("Product not found");
		}
		System.out.println("aaa");
		productImageRepository.deleteByProductId(productId);
		System.out.println("cccc");
		productRepository.deleteById(productId);
		System.out.println("eee");
	}
	
	
}