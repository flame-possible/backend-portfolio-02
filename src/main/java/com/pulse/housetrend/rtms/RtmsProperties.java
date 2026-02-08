package com.pulse.housetrend.rtms;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rtms")
public record RtmsProperties(
        String baseUrl,
        String serviceKey,
        int connectTimeoutMs,
        int readTimeoutMs,
        int maxRetries,
        int backoffMs
) {}