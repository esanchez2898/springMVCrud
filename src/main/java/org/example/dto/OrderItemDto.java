package org.example.dto;

import org.example.entity.embedded.OrderProductValue;

import java.io.Serializable;


public class OrderItemDto implements Serializable {

    private Integer id;

    private Integer orderId;

    private Integer quantity;

    private Double itemPrice;

    private OrderProductDto orderProduct;

    public OrderItemDto() {
    }

    public OrderItemDto(Integer id, Integer orderId, Integer quantity, Double itemPrice, OrderProductDto orderProduct) {
        this.id = id;
        this.orderId = orderId;
        this.quantity = quantity;
        this.itemPrice = itemPrice;
        this.orderProduct = orderProduct;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getItemPrice() {
        return itemPrice;
    }

    public void setItemPrice(Double itemPrice) {
        this.itemPrice = itemPrice;
    }

    public OrderProductDto getOrderProduct() {
        return orderProduct;
    }

    public void setOrderProduct(OrderProductDto orderProduct) {
        this.orderProduct = orderProduct;
    }
}
