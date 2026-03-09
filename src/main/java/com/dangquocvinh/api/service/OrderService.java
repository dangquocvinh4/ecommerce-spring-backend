package com.dangquocvinh.api.service;

import com.dangquocvinh.api.dto.Purchase;
import com.dangquocvinh.api.dto.PurchaseResponse;
import com.dangquocvinh.api.dto.OrderDto;
import com.dangquocvinh.api.entity.Order;
import com.dangquocvinh.api.entity.OrderItem;
import com.dangquocvinh.api.entity.Product;
import com.dangquocvinh.api.entity.User;
import com.dangquocvinh.api.entity.Transaction;
import com.dangquocvinh.api.exception.ResourceNotFoundException;
import com.dangquocvinh.api.exception.AppException;
import com.dangquocvinh.api.repository.OrderRepository;
import com.dangquocvinh.api.repository.ProductRepository;
import com.dangquocvinh.api.repository.UserRepository;
import com.dangquocvinh.api.mapper.OrderMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private ProductRepository productRepository;
    private OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository,
            ProductRepository productRepository, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public PurchaseResponse createOrder(Purchase purchase) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsernameOrEmail(email, email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Order order = orderMapper.toEntity(purchase.getOrder());
        String orderTrackingNumber = generateOrderTrackingNumber();
        order.setOrderTrackingNumber(orderTrackingNumber);
        order.setStatus("PENDING");
        order.setUser(user);

        Set<OrderItem> orderItems = purchase.getOrderItems().stream().map(orderItemDto -> {
            OrderItem item = orderMapper.toOrderItemEntity(orderItemDto);

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", item.getProductId()));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new AppException(HttpStatus.BAD_REQUEST, "Product " + product.getName() + " is out of stock!");
            }

            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);

            return item;
        }).collect(Collectors.toSet());

        orderItems.forEach(order::add);

        Transaction transaction = new Transaction();
        transaction.setStatus("PENDING");
        transaction.setPaymentMethod("CREDIT_CARD");
        transaction.setOrder(order);
        order.setTransaction(transaction);

        orderRepository.save(order);

        return new PurchaseResponse(orderTrackingNumber);
    }

    public Page<OrderDto> getOrdersCurrentUser(Pageable pageable) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return orderRepository.findByUserEmail(email, pageable).map(orderMapper::toDto);
    }

    private String generateOrderTrackingNumber() {
        return UUID.randomUUID().toString();
    }
}
