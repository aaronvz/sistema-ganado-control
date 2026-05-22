package com.ganadocontrol.ganado.domain.processing;

import com.ganadocontrol.ganado.domain.cattle.Cattle;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "cattle_processing",
        uniqueConstraints = {
                @UniqueConstraint(name = "cattle_processing_cattle_id_key", columnNames = {"cattle_id"})
        }
)
public class CattleProcessing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cattle_id", nullable = false, unique = true)
    private Cattle cattle;

    @Column(name = "processed_weight_lbs", nullable = false, precision = 12, scale = 2)
    private BigDecimal processedWeightLbs;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public Long getId() {
        return id;
    }

    public Cattle getCattle() {
        return cattle;
    }

    public void setCattle(Cattle cattle) {
        this.cattle = cattle;
    }

    public BigDecimal getProcessedWeightLbs() {
        return processedWeightLbs;
    }

    public void setProcessedWeightLbs(BigDecimal processedWeightLbs) {
        this.processedWeightLbs = processedWeightLbs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}