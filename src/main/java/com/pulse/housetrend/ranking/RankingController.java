package com.pulse.housetrend.ranking;

import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.metrics.RegionInterestMetricsDailyRepository;
import com.pulse.housetrend.region.Region;
import com.pulse.housetrend.region.RegionRepository;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/rankings")
public class RankingController {

    private final RegionInterestMetricsDailyRepository metricsRepository;
    private final RegionRepository regionRepository;

    public RankingController(RegionInterestMetricsDailyRepository metricsRepository,
                             RegionRepository regionRepository) {
        this.metricsRepository = metricsRepository;
        this.regionRepository = regionRepository;
    }

    public record RankItem(
            int rank,
            String regionCode,
            String fullName,
            long value
    ) {}

    @Operation(summary = "관심도 랭킹", description = "최근 N일 관심 등록 수 기준 TOP 지역 랭킹을 조회합니다.")
    @GetMapping("/regions")
    public  ApiResponse<List<RankItem>> topRegions(
            @RequestParam(defaultValue="7")
            @Min(value=1, message="days는 1 이상이어야 합니다.")
            @Max(value=365, message="days는 365 이하여야 합니다.")
            int days,

            @RequestParam(defaultValue="10")
            @Min(value=1, message="limit는 1 이상이어야 합니다.")
            @Max(value=50, message="limit는 50 이하여야 합니다.")
            int limit
    ) {

        LocalDate to = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate from = to.minusDays(days - 1L);


        var rows = metricsRepository.topInterestAddsWithName(from, to, PageRequest.of(0, limit));

        List<RankItem> result = new ArrayList<>();
        int rank = 1;
        for (var r : rows) {
            result.add(new RankItem(rank++, r.getRegionCode(), r.getFullName(), r.getValue()));
        }
        return ApiResponse.ok(result);

    }
}