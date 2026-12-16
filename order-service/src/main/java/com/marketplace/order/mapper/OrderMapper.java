package com.marketplace.order.mapper;

import com.marketplace.order.dto.OrderDto;
import com.marketplace.order.dto.OrderItemDto;
import com.marketplace.order.entity.Order;
import com.marketplace.order.entity.OrderItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderDto toDto(Order order);

    OrderItemDto toItemDto(OrderItem item);

    List<OrderItemDto> toItemDtos(List<OrderItem> items);
}
