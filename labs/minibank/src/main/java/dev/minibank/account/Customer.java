package dev.minibank.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

@Entity
public class Customer {
    @Id
    private UUID id;
    private String subject;
    @Column(name = "full_name")
    private String fullName;

    protected Customer() {}   // for Hibernate

    public UUID id() { return id; }
    public String fullName() { return fullName; }
}
