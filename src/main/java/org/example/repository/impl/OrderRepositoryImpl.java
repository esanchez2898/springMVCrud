package org.example.repository.impl;

import jakarta.transaction.Transactional;
import org.example.entity.OrderEntity;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class OrderRepositoryImpl implements OrderRepository {
    @Override
    public List<OrderEntity> findAll() {
        return List.of();
    }

    @Override
    public Optional<OrderEntity> findById(Integer orderId) {
        return Optional.empty();
    }

    @Override
    public OrderEntity save(OrderEntity orderEntity) {
        return null;
    }

    @Override
    public void deleteById(Integer orderId) {

    }
}
