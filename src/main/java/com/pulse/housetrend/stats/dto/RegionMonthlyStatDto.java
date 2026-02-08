package com.pulse.housetrend.stats.dto;

import com.pulse.housetrend.stats.RegionStatsMonthly;

public record RegionMonthlyStatDto(
        String ym,
        int dealCount,
        int avgPrice,
        int minPrice,
        int maxPrice
) {
    public static RegionMonthlyStatDto from(RegionStatsMonthly s) {
        return new RegionMonthlyStatDto(
                s.getId().getYm(),
                s.getDealCount(),
                s.getAvgPrice(),
                s.getMinPrice(),
                s.getMaxPrice()
        );
    }
}
