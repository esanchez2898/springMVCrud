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

}
