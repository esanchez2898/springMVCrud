package org.example.entity;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.example.entity.embedded.OrderProductValue;

import java.io.Serializable;

@Entity
@Table(name = "order_items")
public class OrderItemEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(nullable = false, name = "order_id")
    private OrderEntity order;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, name = "item_price")
    private Double itemPrice;

    @Embedded
    private OrderProductValue orderProduct;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public void setOrder(OrderEntity order) {
        this.order = order;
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

    public OrderProductValue getOrderProduct() {
        return orderProduct;
    }

    public void setOrderProduct(OrderProductValue orderProduct) {
        this.orderProduct = orderProduct;
    }
}
