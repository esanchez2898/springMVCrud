package org.example.entity.embedded;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public class PurchaserDetailsValue implements Serializable {

    private String firstname;
    private String lastname;
    private String email;
    private String phone;

}
