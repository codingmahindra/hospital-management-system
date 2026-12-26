package com.portfolio.hospital;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments", uniqueConstraints = @UniqueConstraint(
    name = "uq_provider_slot", columnNames = {"provider_code", "slot_time"}))
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String visitorCode;
    @Column(name = "provider_code", nullable = false, length = 40)
    private String providerCode;
    @Column(name = "slot_time", nullable = false)
    private LocalDateTime slot;
    @Version private long version;

    protected Appointment() {}
    public Appointment(String visitorCode, String providerCode, LocalDateTime slot) {
        this.visitorCode = visitorCode;
        this.providerCode = providerCode;
        this.slot = slot;
    }
    public Long getId() { return id; }
    public String getVisitorCode() { return visitorCode; }
    public String getProviderCode() { return providerCode; }
    public LocalDateTime getSlot() { return slot; }
    public void reschedule(LocalDateTime newSlot) { slot = newSlot; }
}
