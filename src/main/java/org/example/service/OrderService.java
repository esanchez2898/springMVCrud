package org.example.service;

import org.example.dto.OrderDto;

import java.util.List;

public interface OrderService {

    List<OrderDto> findMyOrders();
    OrderDto findMyOrderById(Integer orderId);

    List<OrderDto> findAll();
    OrderDto findById(Integer orderId);
    OrderDto addOrder();
    void deleteById(Integer orderId);

}
