package org.example.entity;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import org.example.entity.embedded.PurchaserDetailsValue;

import java.io.Serializable;
import java.sql.Timestamp;

@Entity
public class OrderEntity implements Serializable {

    private Integer id;

    private Double orderPrice;
    private Timestamp createdTime;

    @Embedded
    private PurchaserDetailsValue purchaserDetails;






}
