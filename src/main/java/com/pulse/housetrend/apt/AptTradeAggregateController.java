package com.pulse.housetrend.apt;

import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.RegionCodeUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/admin/aggregate")
public class AptTradeAggregateController {

    private final AptTradeAggregateService service;

    public AptTradeAggregateController(AptTradeAggregateService service) {
        this.service = service;
    }

    record AggregateResult(int rows) {}

    // 예: /api/v1/admin/aggregate/apt-monthly?regionCode=1168010100&dealYm=202401
    @PostMapping("/apt-monthly")
    public ApiResponse<AggregateResult> aggregate(
            @RequestParam
            @NotBlank
            @Pattern(regexp="\\d{5}(\\d{5})?", message="regionCode는 5자리 또는 10자리 숫자여야 합니다.")
            String regionCode,

            @RequestParam
            @NotBlank
            @Pattern(regexp="\\d{6}", message="dealYm은 YYYYMM 형식이어야 합니다.")
            String dealYm
    ) {
        String lawdCd5 = RegionCodeUtil.toLawdCd5(regionCode);
        int rows = service.aggregateMonthly(lawdCd5, dealYm);
        return ApiResponse.ok(new AggregateResult(rows));
    }
}