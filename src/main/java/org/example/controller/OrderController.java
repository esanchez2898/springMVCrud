package org.example.controller;

import org.example.dto.OrderDto;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping
    @PreAuthorize(value = "hasAuthority('ROLE_USER')")
    public ResponseEntity<OrderDto> addOrder() {
        return new ResponseEntity<>(orderService.addOrder(), HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize(value = "hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<String> deleteOrder(@PathVariable("id") Integer orderId) {
        orderService.deleteById(orderId);
        return new ResponseEntity<>("Order " + orderId + " deleted.", HttpStatus.OK);
    }
}