package org.example.dto;

import java.io.Serializable;
import java.util.List;

public class OrderDto implements Serializable {

    private Integer id;
    private Integer customerId;
    private Double orderPrice;
    private String createdTimeStr;
    private PurchaserDetailsDto purchaserDetails;
    private List<Integer> orderItemIds;
    private OrderAddressDto orderAddress;
    private List<OrderItemDto> items;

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

    public String getCreatedTimeStr() {
        return createdTimeStr;
    }

    public void setCreatedTimeStr(String createdTimeStr) {
        this.createdTimeStr = createdTimeStr;
    }

    public PurchaserDetailsDto getPurchaserDetails() {
        return purchaserDetails;
    }

    public void setPurchaserDetails(PurchaserDetailsDto purchaserDetails) {
        this.purchaserDetails = purchaserDetails;
    }

    public List<Integer> getOrderItemIds() {
        return orderItemIds;
    }

    public void setOrderItemIds(List<Integer> orderItemIds) {
        this.orderItemIds = orderItemIds;
    }

    public OrderAddressDto getOrderAddress() {
        return orderAddress;
    }

    public void setOrderAddress(OrderAddressDto orderAddress) {
        this.orderAddress = orderAddress;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }

}
