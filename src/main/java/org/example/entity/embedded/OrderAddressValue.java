package org.example.entity.embedded;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class OrderAddressValue implements Serializable {

    @Column(nullable = false, length = 200)
    private String country;

    @Column(nullable = false, length = 200)
    private String state;

    @Column(nullable = false, length = 200)
    private String city;

    @Column(nullable = false, length = 300, columnDefinition = "text")
    private String street;

    @Column(nullable = false, length = 10, name = "postal_code")
    private String postalCode;

    @Column(length = 300, columnDefinition = "text", name = "delivery_instructions")
    private String deliveryInstructions;

}
