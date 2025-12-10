package com.example.demo.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.entities.Order;
import com.example.demo.entities.OrderItem;
import com.example.demo.entities.OrderStatus;
import com.example.demo.repositories.OrderItemRepository;
import com.example.demo.repositories.OrderRepository;
import com.example.demo.repositories.ProductRepository;

@Service
public class AdminBusinessService {

	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final ProductRepository productRepository;
	
	@Autowired
	public AdminBusinessService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			ProductRepository productRepository) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.productRepository = productRepository;
	}
	
	public Map<String, Object> calculateMonthlyBusiness(int month, int year) {
		System.out.println("aaa");
		List<Order> successfulOrders = orderRepository.findSuccessfulOrdersByMonthAndYear(month, year);
		if (successfulOrders == null || successfulOrders.isEmpty()) {
            return Map.of();   // return empty map
        }
		System.out.println("fff");
		return calculateBusinessMetrics(successfulOrders);
	}
	
	public Map<String, Object> calculateDailyBusiness(LocalDate date) {
		System.out.println("ggg");
		List<Order> successfulOrders = orderRepository.findSuccessfulOrdersByDate(date);
		if (successfulOrders == null || successfulOrders.isEmpty()) {
			System.out.print("xxss");
            return Map.of();
        }
		System.out.println("lll");
		return calculateBusinessMetrics(successfulOrders);
	}
	
	public Map<String, Object> calculateYearlyBusiness(int year) {
		System.out.println("kkk");
		List<Order> successfulOrders = orderRepository.findSuccessfulOrderByYear(year);
		if (successfulOrders == null || successfulOrders.isEmpty()) {
            return Map.of();
        }
		System.out.println("uuu");
		return calculateBusinessMetrics(successfulOrders);
	}
	
	public Map<String, Object> calculateOverallBusiness() {
		System.out.println("yyy");
		List<Order> successfulOrders = orderRepository.findAllByStatus(OrderStatus.SUCCESS);
		System.out.println("ooo");
		BigDecimal totalBusiness = orderRepository.calculateOverallBusiness();
		System.out.println("ddd");
		Map<String, Object> response = calculateBusinessMetrics(successfulOrders);
		if (response.isEmpty()) {
			return Map.of();
		}
		System.out.println(totalBusiness);
		response.put("totalBusiness", totalBusiness.doubleValue());
		return response;
	}
	
	private Map<String, Object> calculateBusinessMetrics(List<Order> orders) {
		System.out.println("jjj");
		double totalRevenue = 0.0;
		Map<String, Integer> categorySales = new HashMap<>();
		
		for (Order order: orders) {
			System.out.println("kkk");
			totalRevenue += order.getTotalAmount().doubleValue();
			
			List<OrderItem> items = orderItemRepository.findByOrderId(order.getOrderId());
			System.out.println("qqq");
			for (OrderItem item: items) {
				String categoryName = productRepository.findCategoryNameByProductId(item.getProductId());
				System.out.println(categoryName);
				categorySales.put(categoryName, categorySales.getOrDefault(categoryName, 0) + item.getQuantity());
				System.out.println("nnn");
			}
		}
		
		Map<String, Object> metrics = new HashMap<>();
		metrics.put("totalRevenue", totalRevenue);
		metrics.put("categorySales", categorySales);
		return metrics;
	}
	
	
}
