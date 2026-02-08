package com.pulse.housetrend.stats;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RegionStatsMonthlyId implements Serializable {

    @Column(name = "region_code", length = 5, nullable = false)
    private String lawdCd5;

    @Column(name = "ym", length = 6, nullable = false)
    private String ym;

    @Column(name = "housing_type", length = 20, nullable = false)
    private String housingType;

    protected RegionStatsMonthlyId() {}

    public RegionStatsMonthlyId(String lawdCd5, String ym, String housingType) {
        this.lawdCd5 = lawdCd5;
        this.ym = ym;
        this.housingType = housingType;
    }

    public String getLawdCd5() { return lawdCd5; }
    public String getYm() { return ym; }
    public String getHousingType() { return housingType; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegionStatsMonthlyId that)) return false;
        return Objects.equals(lawdCd5, that.lawdCd5)
                && Objects.equals(ym, that.ym)
                && Objects.equals(housingType, that.housingType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lawdCd5, ym, housingType);
    }
}
