package org.example.entity;

import jakarta.persistence.*;
import org.example.entity.embedded.OrderAddressValue;
import org.example.entity.embedded.OrderProductValue;
import org.example.entity.embedded.PurchaserDetailsValue;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "orders")
public class OrderEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, name = "customer_id")
    private Integer customerId;

    @Column(nullable = false, name = "order_price")
    private Double orderPrice;

    @Column(nullable = false, name = "created_time")
    private Timestamp createdTime;

    @Embedded
    private PurchaserDetailsValue purchaserDetails;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "order", orphanRemoval = true)
    private List<OrderItemEntity> orderItems;

    @Embedded
    private OrderAddressValue orderAddress;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getOrderPrice() {
        return orderPrice;
    }

    public void setOrderPrice(Double orderPrice) {
        this.orderPrice = orderPrice;
    }

    public Timestamp getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Timestamp createdTime) {
        this.createdTime = createdTime;
    }

    public PurchaserDetailsValue getPurchaserDetails() {
        return purchaserDetails;
    }

    public void setPurchaserDetails(PurchaserDetailsValue purchaserDetails) {
        this.purchaserDetails = purchaserDetails;
    }

    public List<OrderItemEntity> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemEntity> orderItems) {
        this.orderItems = orderItems;
    }

    public OrderAddressValue getOrderAddress() {
        return orderAddress;
    }

    public void setOrderAddress(OrderAddressValue orderAddress) {
        this.orderAddress = orderAddress;
    }
    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }
}
