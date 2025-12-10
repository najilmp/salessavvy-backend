package com.example.demo.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entities.Category;
import com.example.demo.entities.Product;
import com.example.demo.entities.ProductImage;
import com.example.demo.repositories.CategoryRepository;
import com.example.demo.repositories.ProductImageRepository;
import com.example.demo.repositories.ProductRepository;

@Service
public class ProductService {
	@Autowired
	private ProductRepository productRepository;
	@Autowired
	private ProductImageRepository productImageRepository;
	@Autowired
	private CategoryRepository categoryRepository;
	
	public List<Product> getProductByCategory(String categoryName) {

        if (categoryName == null || categoryName.isEmpty()) {
            return productRepository.findAll();
        }

        Category category = categoryRepository.findByCategoryName(categoryName)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return productRepository.findByCategory_CategoryId(category.getCategoryId());
    }
	
	public List<String> getProductImages(Integer prdouctId) {
		List<ProductImage> productImages = productImageRepository.findByProduct_ProductId(prdouctId);
		List<String> imageUrls = new ArrayList<>();
		for (ProductImage image: productImages) {
			imageUrls.add(image.getImage_url());
		}
		return imageUrls;
	}
	
	public int getStock(int productId) {
		Optional<Product> optionalProduct = productRepository.findByProductId(productId);
		if (optionalProduct.isPresent()) {
			Product exisitngProduct = optionalProduct.get();
			return exisitngProduct.getStock();
		} else {
	        return 0;
	    }
	}
	
	public void stockUpdate(int productId, int quantity) {
		Optional<Product> optionalProduct = productRepository.findByProductId(productId);
		
		if (optionalProduct.isPresent()) {
			Product exisitngProduct = optionalProduct.get();
			int newStock = exisitngProduct.getStock() - quantity;
			exisitngProduct.setStock(newStock);
			productRepository.save(exisitngProduct);
		} else {
	        System.out.println("Product not found");
	    }
	}
}
