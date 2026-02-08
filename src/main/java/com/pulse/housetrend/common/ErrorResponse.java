package com.pulse.housetrend.common;

public record ErrorResponse(
        String code,
        String message
) {}