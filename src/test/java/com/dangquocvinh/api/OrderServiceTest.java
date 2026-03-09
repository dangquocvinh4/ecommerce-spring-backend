package com.dangquocvinh.api;

import com.dangquocvinh.api.dto.OrderDto;
import com.dangquocvinh.api.dto.OrderItemDto;
import com.dangquocvinh.api.dto.Purchase;
import com.dangquocvinh.api.dto.PurchaseResponse;
import com.dangquocvinh.api.entity.Order;
import com.dangquocvinh.api.entity.OrderItem;
import com.dangquocvinh.api.entity.Product;
import com.dangquocvinh.api.entity.User;
import com.dangquocvinh.api.exception.AppException;
import com.dangquocvinh.api.mapper.OrderMapper;
import com.dangquocvinh.api.repository.OrderRepository;
import com.dangquocvinh.api.repository.ProductRepository;
import com.dangquocvinh.api.repository.UserRepository;
import com.dangquocvinh.api.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Purchase purchase;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("test@test.com");
        user.setUsername("testuser");

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(100));
        product.setStockQuantity(10);

        OrderDto orderDto = new OrderDto();
        orderDto.setTotalQuantity(2);
        orderDto.setTotalPrice(BigDecimal.valueOf(200));

        OrderItemDto orderItemDto = new OrderItemDto();
        orderItemDto.setProductId(1L);
        orderItemDto.setQuantity(2);

        purchase = new Purchase();
        purchase.setOrder(orderDto);
        purchase.setOrderItems(Set.of(orderItemDto));

        SecurityContextHolder.setContext(securityContext);
        lenient().when(securityContext.getAuthentication()).thenReturn(
                new UsernamePasswordAuthenticationToken("test@test.com", "password"));
    }

    @Test
    void testCreateOrder_Success() {
        Order orderEntity = new Order();
        OrderItem orderItemEntity = new OrderItem();
        orderItemEntity.setProductId(1L);
        orderItemEntity.setQuantity(2);

        when(userRepository.findByUsernameOrEmail(anyString(), anyString())).thenReturn(Optional.of(user));
        when(orderMapper.toEntity(any(OrderDto.class))).thenReturn(orderEntity);
        when(orderMapper.toOrderItemEntity(any(OrderItemDto.class))).thenReturn(orderItemEntity);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(orderEntity);

        PurchaseResponse response = orderService.createOrder(purchase);

        assertNotNull(response.getOrderTrackingNumber());
        assertEquals(8, product.getStockQuantity());
        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(orderEntity);
    }

    @Test
    void testCreateOrder_Fail_OutOfStock() {
        product.setStockQuantity(1); // Set stock lower than order quantity (2)

        Order orderEntity = new Order();
        OrderItem orderItemEntity = new OrderItem();
        orderItemEntity.setProductId(1L);
        orderItemEntity.setQuantity(2);

        when(userRepository.findByUsernameOrEmail(anyString(), anyString())).thenReturn(Optional.of(user));
        when(orderMapper.toEntity(any(OrderDto.class))).thenReturn(orderEntity);
        when(orderMapper.toOrderItemEntity(any(OrderItemDto.class))).thenReturn(orderItemEntity);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        AppException exception = assertThrows(AppException.class, () -> orderService.createOrder(purchase));

        assertEquals("Product Test Product is out of stock!", exception.getMessage());
        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(Order.class));
    }
}
