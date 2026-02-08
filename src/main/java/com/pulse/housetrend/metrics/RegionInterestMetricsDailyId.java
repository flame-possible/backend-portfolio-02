package com.pulse.housetrend.metrics;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class RegionInterestMetricsDailyId implements Serializable {

    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;

    @Column(name = "region_code", length = 20, nullable = false)
    private String regionCode;

    protected RegionInterestMetricsDailyId() {}

    public RegionInterestMetricsDailyId(LocalDate metricDate, String regionCode) {
        this.metricDate = metricDate;
        this.regionCode = regionCode;
    }

    public LocalDate getMetricDate() { return metricDate; }
    public String getRegionCode() { return regionCode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegionInterestMetricsDailyId that)) return false;
        return Objects.equals(metricDate, that.metricDate) &&
                Objects.equals(regionCode, that.regionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(metricDate, regionCode);
    }
}
