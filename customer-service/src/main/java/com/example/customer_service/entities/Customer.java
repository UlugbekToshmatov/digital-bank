package com.example.customer_service.entities;

import com.example.customer_service.enums.KycStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Getter
@Setter
@Entity
@Table(
    name = "customers",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_customers_email", columnNames = "email"),
        @UniqueConstraint(name = "uq_customers_external_id", columnNames = "external_id")
    }
)
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;                        // for optimistic locking

    @Column(name="first_name", nullable=false)
    private String firstName;

    @Column(name="last_name", nullable=false)
    private String lastName;

    @Column(name="email", nullable=false)
    private String email;

    @Column(name="phone")
    private String phone;

    @Column(name="address",    nullable=false)
    private String address;

    @Column(name="external_id", nullable=false, unique=true)
    private String externalId;                      // to detect retries for create requests (like idempotency key)

    @Enumerated(EnumType.STRING)
    @Column(name="kyc_status", nullable=false)
    private KycStatus kycStatus;

    @Column(name="active", nullable=false)
    private Boolean active;

    @Column(name="request_fingerprint", nullable=false)
    private String requestFingerprint;              // request hash for replay detection

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt;

    @Column(name="updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        this.version = 0;
        this.kycStatus = KycStatus.PENDING;
        this.active = false;
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
