package com.pulse.housetrend.apt;

import com.pulse.housetrend.apt.dto.RawMonthlyStatDto;
import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.RegionCodeUtil;
import com.pulse.housetrend.common.validation.YmRange;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/admin/stats")
public class AptRawStatsAdminController {

    private final AptTradeRawStatsRepository rawStatsRepository;

    public AptRawStatsAdminController(AptTradeRawStatsRepository rawStatsRepository) {
        this.rawStatsRepository = rawStatsRepository;
    }

    // 예: /api/v1/admin/stats/raw?regionCode=1168010100&fromYm=202401&toYm=202412
    @GetMapping("/raw")
    public ApiResponse<List<RawMonthlyStatDto>> rawMonthly(
            @RequestParam
            @NotBlank
            @Pattern(regexp="\\d{5}(\\d{5})?", message="regionCode는 5자리 또는 10자리 숫자여야 합니다.")
            String regionCode,

            @Valid @ModelAttribute YmRange range
    ) {
        String fromYm = range.fromYm();
        String toYm = range.toYm();

        String lawdCd5 = RegionCodeUtil.toLawdCd5(regionCode);

        var rows = rawStatsRepository.aggregateMonthly(lawdCd5, fromYm, toYm);

        var result = rows.stream()
                .map(r -> new RawMonthlyStatDto(
                        r.getYm(),
                        r.getDealCount(),
                        r.getAvgPrice(),
                        r.getMinPrice(),
                        r.getMaxPrice()
                ))
                .toList();

        return ApiResponse.ok(result);
    }
}
