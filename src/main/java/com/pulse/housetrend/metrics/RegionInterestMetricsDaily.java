package com.pulse.housetrend.metrics;

import jakarta.persistence.*;

@Entity
@Table(name = "region_interest_metrics_daily")
public class RegionInterestMetricsDaily {

    @EmbeddedId
    private RegionInterestMetricsDailyId id;

    @Column(name = "interest_add_count", nullable = false)
    private int interestAddCount;

    @Column(name = "interest_remove_count", nullable = false)
    private int interestRemoveCount;

    protected RegionInterestMetricsDaily() {}

    public RegionInterestMetricsDaily(RegionInterestMetricsDailyId id) {
        this.id = id;
        this.interestAddCount = 0;
        this.interestRemoveCount = 0;
    }

    public RegionInterestMetricsDailyId getId() { return id; }
    public int getInterestAddCount() { return interestAddCount; }
    public int getInterestRemoveCount() { return interestRemoveCount; }

    public void incAdd() { this.interestAddCount += 1; }
    public void incRemove() { this.interestRemoveCount += 1; }
}
