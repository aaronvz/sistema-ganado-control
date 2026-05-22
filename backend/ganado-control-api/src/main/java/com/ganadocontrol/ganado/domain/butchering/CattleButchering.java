package com.ganadocontrol.ganado.domain.butchering;

import com.ganadocontrol.ganado.domain.cattle.Cattle;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "cattle_butchering",
        uniqueConstraints = {
                @UniqueConstraint(name = "cattle_butchering_cattle_id_key", columnNames = {"cattle_id"})
        }
)
public class CattleButchering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cattle_id", nullable = false, unique = true)
    private Cattle cattle;

    @Column(name = "front_lbs", nullable = false, precision = 12, scale = 2)
    private BigDecimal frontLbs;

    @Column(name = "middle_lbs", nullable = false, precision = 12, scale = 2)
    private BigDecimal middleLbs;

    @Column(name = "rear_lbs", nullable = false, precision = 12, scale = 2)
    private BigDecimal rearLbs;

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

        if (frontLbs == null) {
            frontLbs = BigDecimal.ZERO;
        }
        if (middleLbs == null) {
            middleLbs = BigDecimal.ZERO;
        }
        if (rearLbs == null) {
            rearLbs = BigDecimal.ZERO;
        }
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

    public BigDecimal getFrontLbs() {
        return frontLbs;
    }

    public void setFrontLbs(BigDecimal frontLbs) {
        this.frontLbs = frontLbs;
    }

    public BigDecimal getMiddleLbs() {
        return middleLbs;
    }

    public void setMiddleLbs(BigDecimal middleLbs) {
        this.middleLbs = middleLbs;
    }

    public BigDecimal getRearLbs() {
        return rearLbs;
    }

    public void setRearLbs(BigDecimal rearLbs) {
        this.rearLbs = rearLbs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}