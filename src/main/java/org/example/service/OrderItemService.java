package org.example.service;

import org.example.dto.OrderItemDto;
import org.example.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

public interface OrderItemService {

    List<OrderItemDto> findAll();
    OrderItemEntity findById(Integer orderItemId);
    List<OrderItemEntity> findAllByOrderId(Integer orderId);
    OrderItemEntity save(OrderItemEntity orderItemEntity);
    void deleteById(Integer orderItemId);
}
