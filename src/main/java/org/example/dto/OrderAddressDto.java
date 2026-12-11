package org.example.dto;

import jakarta.persistence.Column;

import java.io.Serializable;

public class OrderAddressDto implements Serializable {

    private String country;
    private String state;
    private String city;
    private String street;
    private String postalCode;
    private String deliveryInstructions;
}
