package com.autobridge.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String make;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(nullable = false)
    private int yearMade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private IdentifierType identifierType;

    @Column(nullable = false, length = 20)
    private String identifier;

    protected Vehicle() {
        // required by JPA
    }

    public Vehicle(String make, String model, int yearMade, IdentifierType identifierType, String identifier) {
        this.make = make;
        this.model = model;
        this.yearMade = yearMade;
        this.identifierType = identifierType;
        this.identifier = identifier;
    }

    public String getMake() { return make; }
    public String getModel() { return model; }
    public int getYearMade() { return yearMade; }
    public IdentifierType getIdentifierType() { return identifierType; }
    public String getIdentifier() { return identifier; }
}
