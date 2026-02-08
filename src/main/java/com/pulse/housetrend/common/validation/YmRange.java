package com.pulse.housetrend.common.validation;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public record YmRange(
        @NotBlank
        @Pattern(regexp="\\d{4}(0[1-9]|1[0-2])", message="fromYm은 YYYYMM 형식이어야 합니다.")
        String fromYm,

        @NotBlank
        @Pattern(regexp="\\d{4}(0[1-9]|1[0-2])", message="toYm은 YYYYMM 형식이어야 합니다.")
        String toYm
) {
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyyMM");

    @AssertTrue(message="fromYm은 toYm보다 이전(또는 동일)이어야 합니다.")
    public boolean isOrderValid() {
        if (fromYm == null || toYm == null) return true;
        return fromYm.compareTo(toYm) <= 0; // YYYYMM은 문자열 비교로도 OK
    }

    @AssertTrue(message="기간은 최대 24개월까지 가능합니다.")
    public boolean isMaxRangeValid() {
        if (fromYm == null || toYm == null) return true;
        // 순서가 틀리면 order 메시지가 먼저 뜨도록 여기선 true 처리
        if (fromYm.compareTo(toYm) > 0) return true;

        YearMonth from = YearMonth.parse(fromYm, F);
        YearMonth to = YearMonth.parse(toYm, F);
        long monthsInclusive = ChronoUnit.MONTHS.between(from, to) + 1; // 포함
        return monthsInclusive <= 24;
    }
}

