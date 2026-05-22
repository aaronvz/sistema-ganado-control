package com.ganadocontrol.ganado.domain.cattle;

import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "cattle",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_cattle_trip_number", columnNames = {"truck_trip_id", "cattle_number"})
        }
)
public class Cattle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "truck_trip_id", nullable = false)
    private TruckTrip truckTrip;

    @Column(name = "cattle_number", nullable = false, length = 50)
    private String cattleNumber;

    @Column(name = "live_weight_lbs", nullable = false, precision = 12, scale = 2)
    private BigDecimal liveWeightLbs;

    @Column(name = "buy_price_per_lb", nullable = false, precision = 12, scale = 2)
    private BigDecimal buyPricePerLb;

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

    public TruckTrip getTruckTrip() {
        return truckTrip;
    }

    public void setTruckTrip(TruckTrip truckTrip) {
        this.truckTrip = truckTrip;
    }

    public String getCattleNumber() {
        return cattleNumber;
    }

    public void setCattleNumber(String cattleNumber) {
        this.cattleNumber = cattleNumber;
    }

    public BigDecimal getLiveWeightLbs() {
        return liveWeightLbs;
    }

    public void setLiveWeightLbs(BigDecimal liveWeightLbs) {
        this.liveWeightLbs = liveWeightLbs;
    }

    public BigDecimal getBuyPricePerLb() {
        return buyPricePerLb;
    }

    public void setBuyPricePerLb(BigDecimal buyPricePerLb) {
        this.buyPricePerLb = buyPricePerLb;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}