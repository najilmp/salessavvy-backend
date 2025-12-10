package com.example.demo.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repositories.OrderRepository;
import com.example.demo.repositories.UsersRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import com.example.demo.entities.CartItem;
import com.example.demo.entities.Order;
import com.example.demo.entities.OrderItem;
import com.example.demo.entities.OrderStatus;
import com.example.demo.entities.Product;
import com.example.demo.entities.Users;
import com.example.demo.repositories.CartRepository;
import com.example.demo.repositories.OrderItemRepository;

@Service
public class PaymentService {

	@Value("${razorpay.keyId}")
	private String razorpayKeyId;

	@Value("${razorpay.keySecret}")
	private String razorpayKeySecret;


    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;
	
	@Transactional
	public String createOrder(int userId, BigDecimal totalAmount) throws RazorpayException {
		RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
		
		var orderRequest = new JSONObject();
		orderRequest.put("amount", totalAmount.multiply(BigDecimal.valueOf(100)).intValue());
		orderRequest.put("currency", "INR");
		orderRequest.put("receipt", "txn_" + System.currentTimeMillis());
		
		com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
		
		Order order = new Order();
		order.setOrderId(razorpayOrder.get("id"));
		order.setUserId(userId);
		order.setTotalAmount(totalAmount);
		order.setStatus(OrderStatus.PENDING);
		order.setCreatedAt(LocalDateTime.now());
		orderRepository.save(order);
		
		return razorpayOrder.get("id");
	}
	
	@Transactional
    public boolean verifyPayment(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature,
            int userId
    ) {
        try {
            // ---- 1. Find User ----
            Users user = usersRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // ---- 2. Verify Signature ----
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", razorpayOrderId);
            attributes.put("razorpay_payment_id", razorpayPaymentId);
            attributes.put("razorpay_signature", razorpaySignature);

            boolean isSignatureValid =
                    com.razorpay.Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
            
            Order order = orderRepository.findById(razorpayOrderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            if (!isSignatureValid) {
            	order.setStatus(OrderStatus.FAILED);
            	order.setUpdatedAt(LocalDateTime.now());
                orderRepository.save(order);
                return false;
            };

            // ---- 3. Update Order Status ----

            order.setStatus(OrderStatus.SUCCESS);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);

            // ---- 4. Fetch Cart Items ----
            List<CartItem> cartItems = cartRepository.findByUserId(user.getUser_id());

            // ---- 5. Convert Cart → OrderItems ----
            for (CartItem cartItem : cartItems) {
            	
            	Product product = cartItem.getProduct();
            	product.setStock(product.getStock() - cartItem.getQuantity());
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProductId(cartItem.getProduct().getProductId());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPricePerUnit(cartItem.getProduct().getPrice());
                orderItem.setTotalPrice(
                        cartItem.getProduct().getPrice()
                                .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                );
                orderItemRepository.save(orderItem);
            }

            // ---- 6. Clear Cart ----
            cartRepository.deleteAll(cartItems);

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
