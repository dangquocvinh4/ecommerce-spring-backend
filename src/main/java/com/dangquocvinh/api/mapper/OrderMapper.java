package com.dangquocvinh.api.mapper;

import com.dangquocvinh.api.dto.OrderDto;
import com.dangquocvinh.api.dto.OrderItemDto;
import com.dangquocvinh.api.entity.Order;
import com.dangquocvinh.api.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "orderItems", source = "orderItems")
    OrderDto toDto(Order order);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "transaction", ignore = true)
    Order toEntity(OrderDto orderDto);

    OrderItemDto toOrderItemDto(OrderItem orderItem);

    @Mapping(target = "order", ignore = true)
    OrderItem toOrderItemEntity(OrderItemDto orderItemDto);
}
