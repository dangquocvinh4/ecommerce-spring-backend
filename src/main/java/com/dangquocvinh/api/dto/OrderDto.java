package com.dangquocvinh.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
public class OrderDto {
    private Long id;

    @NotBlank(message = "Order tracking number cannot be blank")
    private String orderTrackingNumber;

    @Min(value = 1, message = "Total quantity must be at least 1")
    private int totalQuantity;

    @NotNull(message = "Total price cannot be null")
    @Min(value = 0, message = "Total price must be non-negative")
    private BigDecimal totalPrice;

    @NotBlank(message = "Status cannot be blank")
    private String status;

    private LocalDateTime dateCreated;
    private Set<OrderItemDto> orderItems;
}
