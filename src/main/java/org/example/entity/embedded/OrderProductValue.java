package org.example.entity.embedded;

import jakarta.persistence.*;
import org.example.entity.CategoryEntity;

import java.io.Serializable;

@Embeddable
public class OrderProductValue implements Serializable {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Double discount;


}
