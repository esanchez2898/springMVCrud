package org.example.dto;

import org.example.entity.embedded.OrderProductValue;

import java.io.Serializable;

public class OrderItemDto implements Serializable {

    private Integer id;

    private Integer orderId;

    private Integer quantity;

    private Double itemPrice;

    private OrderProductDto orderProduct;
}
