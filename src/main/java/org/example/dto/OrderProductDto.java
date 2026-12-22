package org.example.dto;

import jakarta.persistence.Column;

import java.io.Serializable;

public class OrderProductDto implements Serializable {

    private String name;
    private Double price;
    private Double discount;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }
}
