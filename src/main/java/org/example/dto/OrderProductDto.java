package org.example.dto;

import jakarta.persistence.Column;

import java.io.Serializable;

public class OrderProductDto implements Serializable {

    private String name;
    private Double price;
    private Double discount;
}
