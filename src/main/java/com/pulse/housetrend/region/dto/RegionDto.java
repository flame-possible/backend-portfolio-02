package com.pulse.housetrend.region.dto;

import com.pulse.housetrend.region.Region;

public record RegionDto(
        String regionCode,
        String fullName
) {
    public static RegionDto from(Region r) {
        return new RegionDto(r.getRegionCode(), r.getFullName());
    }
}