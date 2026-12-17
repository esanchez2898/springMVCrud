package org.example.service;

import org.example.dto.OrderDto;
import org.example.entity.OrderEntity;

import java.util.List;
import java.util.Optional;

public interface OrderService {

    List<OrderDto> findAll();
    OrderDto findById(Integer orderId);
    OrderDto save(OrderDto orderDto);
    void deleteById(Integer orderId);

}
