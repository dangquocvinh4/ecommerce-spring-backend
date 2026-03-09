package com.dangquocvinh.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Set;

@Data
public class Purchase {
    @NotNull(message = "Order cannot be null")
    @Valid
    private OrderDto order;

    @NotEmpty(message = "Order items cannot be empty")
    @Valid
    private Set<OrderItemDto> orderItems;
}
