package com.autobridge.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "import_records")
public class ImportRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(nullable = false, length = 100)
    private String importerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShipmentStatus status;

    @Column(nullable = false)
    private LocalDate registeredOn;

    protected ImportRecord() {
        // required by JPA
    }

    private ImportRecord(String reference, Vehicle vehicle, String importerName, LocalDate registeredOn) {
        this.reference = reference;
        this.vehicle = vehicle;
        this.importerName = importerName;
        this.status = ShipmentStatus.REGISTERED;
        this.registeredOn = registeredOn;
    }

    /** A new record always starts with the status REGISTERED. */
    public static ImportRecord register(String reference, Vehicle vehicle, String importerName, LocalDate today) {
        return new ImportRecord(reference, vehicle, importerName, today);
    }

    /**
     * Moves the record to the next status when evidence is supplied (FR-09).
     * Without evidence the status stays the same (FR-10).
     *
     * @return true if the status changed
     */
    public boolean recordMilestone(ShipmentStatus next, String evidenceRef) {
        if (next == ShipmentStatus.CLOSED || next.ordinal() != status.ordinal() + 1) {
            throw new IllegalStateException("Cannot move from " + status + " to " + next);
        }
        if (evidenceRef == null || evidenceRef.isBlank()) {
            return false;
        }
        status = next;
        return true;
    }

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public Vehicle getVehicle() { return vehicle; }
    public String getImporterName() { return importerName; }
    public ShipmentStatus getStatus() { return status; }
    public LocalDate getRegisteredOn() { return registeredOn; }
}
