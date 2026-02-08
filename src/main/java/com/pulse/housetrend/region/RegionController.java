package com.pulse.housetrend.region;
import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.RegionCodeUtil;
import com.pulse.housetrend.common.validation.YmRange;
import com.pulse.housetrend.region.dto.RegionDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import com.pulse.housetrend.stats.RegionStatsMonthlyRepository;
import com.pulse.housetrend.stats.dto.RegionMonthlyStatDto;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1")
public class RegionController {

    private final RegionRepository regionRepository;
    private final RegionStatsMonthlyRepository statsRepository;

    public RegionController(
            RegionRepository regionRepository,
            RegionStatsMonthlyRepository statsRepository
    ) {
        this.regionRepository = regionRepository;
        this.statsRepository = statsRepository;
    }

    @Operation(
            summary = "지역 월별 통계 조회",
            description = "월별 거래 통계를 조회합니다. (사전 집계 테이블 기반)"
    )
    @GetMapping("/regions/{regionCode}/stats")
    public ApiResponse<List<RegionMonthlyStatDto>> stats(
            @PathVariable
            @Pattern(regexp="\\d{5}(\\d{5})?", message="regionCode는 5자리 또는 10자리 숫자여야 합니다.")
            String regionCode,

            @Valid @ModelAttribute YmRange range,

            @RequestParam
            @Pattern(regexp="[A-Za-z_]{1,20}", message="housingType 형식이 올바르지 않습니다.")
            String housingType
    ) {
        String fromYm = range.fromYm();
        String toYm = range.toYm();
        String lawdCd5 = RegionCodeUtil.toLawdCd5(regionCode);

        var result = statsRepository
                .findByIdLawdCd5AndIdHousingTypeAndIdYmBetweenOrderByIdYmAsc(
                        lawdCd5, housingType, fromYm, toYm
                )
                .stream()
                .map(RegionMonthlyStatDto::from)
                .toList();

        return ApiResponse.ok(result);
    }


    @Operation(summary = "지역 검색", description = "지역명으로 행정동을 검색합니다.")
    @GetMapping("/regions")
    public ApiResponse<Page<RegionDto>> search(
            @RequestParam
            @NotBlank(message="query는 필수입니다.")
            @Size(max=50, message="query는 50자 이하여야 합니다.")
            String query,

            @RequestParam(defaultValue="0")
            @Min(value=0, message="page는 0 이상이어야 합니다.")
            int page,

            @RequestParam(defaultValue="20")
            @Min(value=1, message="size는 1 이상이어야 합니다.")
            @Max(value=100, message="size는 100 이하여야 합니다.")
            int size
    ) {
        var result = regionRepository
                .findByFullNameContainingIgnoreCase(query, PageRequest.of(page, size))
                .map(RegionDto::from);

        return ApiResponse.ok(result);
    }
}
