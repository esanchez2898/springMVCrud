package org.example.repository;

import org.example.entity.OrderEntity;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    List<OrderEntity> findAllByCustomerId(Integer customerId);
    List<OrderEntity> findAll();
    Optional<OrderEntity> findById(Integer orderId);
    OrderEntity save(OrderEntity orderEntity);
    void deleteById(Integer orderId);

    //Optional<Double> calculateTotalPrice(Integer cartId);

}
