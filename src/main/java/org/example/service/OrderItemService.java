package org.example.service;

import org.example.dto.OrderItemDto;
import org.example.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

public interface OrderItemService {

    List<OrderItemDto> findAll();
    OrderItemDto findById(Integer orderItemId);
    List<OrderItemDto> findAllByOrderId(Integer orderId);
    OrderItemDto save(OrderItemDto orderItemDto);
    void deleteById(Integer orderItemId);
}
