package org.example.repository;

import org.example.entity.OrderEntity;
import org.example.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository {

    List<OrderItemEntity> findAll();
    Optional<OrderItemEntity> findById(Integer orderItemId);
    List<OrderItemEntity> findAllByOrderId(Integer orderId);
    OrderItemEntity save(OrderItemEntity orderItemEntity);
    void deleteById(Integer orderItemId);

}
