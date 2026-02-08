package com.pulse.housetrend.apt.dto;

public record RawMonthlyStatDto(
        String ym,       // YYYYMM
        int dealCount,
        int avgPrice,
        int minPrice,
        int maxPrice
) {}
