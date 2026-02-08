package com.pulse.housetrend.region;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "regions")
public class Region {

    @Id
    @Column(name = "region_code", length = 20, nullable = false)
    private String regionCode;

    @Column(name = "sido", length = 30, nullable = false)
    private String sido;

    @Column(name = "sigungu", length = 30, nullable = false)
    private String sigungu;

    @Column(name = "dong", length = 50, nullable = false)
    private String dong;

    @Column(name = "full_name", length = 120, nullable = false)
    private String fullName;

    protected Region() { }

    public Region(String regionCode, String sido, String sigungu, String dong, String fullName) {
        this.regionCode = regionCode;
        this.sido = sido;
        this.sigungu = sigungu;
        this.dong = dong;
        this.fullName = fullName;
    }

    public String getRegionCode() { return regionCode; }
    public String getSido() { return sido; }
    public String getSigungu() { return sigungu; }
    public String getDong() { return dong; }
    public String getFullName() { return fullName; }
}