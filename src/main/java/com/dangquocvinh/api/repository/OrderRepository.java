package com.dangquocvinh.api.repository;

import com.dangquocvinh.api.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserEmail(@Param("email") String email, Pageable pageable);

    Optional<Order> findByOrderTrackingNumber(String orderTrackingNumber);
}
