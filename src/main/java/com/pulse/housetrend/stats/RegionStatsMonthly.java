package com.pulse.housetrend.stats;

import jakarta.persistence.*;

@Entity
@Table(name = "region_stats_monthly")
public class RegionStatsMonthly {

    @EmbeddedId
    private RegionStatsMonthlyId id;

    @Column(name = "deal_count", nullable = false)
    private int dealCount;

    @Column(name = "avg_price", nullable = false)
    private int avgPrice;

    @Column(name = "min_price", nullable = false)
    private int minPrice;

    @Column(name = "max_price", nullable = false)
    private int maxPrice;

    protected RegionStatsMonthly() {}

    public RegionStatsMonthly(RegionStatsMonthlyId id, int dealCount, int avgPrice, int minPrice, int maxPrice) {
        this.id = id;
        this.dealCount = dealCount;
        this.avgPrice = avgPrice;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public RegionStatsMonthlyId getId() { return id; }
    public int getDealCount() { return dealCount; }
    public int getAvgPrice() { return avgPrice; }
    public int getMinPrice() { return minPrice; }
    public int getMaxPrice() { return maxPrice; }
}
