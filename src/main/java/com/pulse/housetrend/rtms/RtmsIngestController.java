package com.pulse.housetrend.rtms;

import com.pulse.housetrend.apt.AptTradeRaw;
import com.pulse.housetrend.apt.AptTradeRawRepository;
import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.RegionCodeUtil;
import com.pulse.housetrend.rtms.dto.RtmsAptTradeResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/admin/rtms")
public class RtmsIngestController {

    private final RtmsIngestService ingestService;

    public RtmsIngestController(RtmsIngestService ingestService) {
        this.ingestService = ingestService;
    }

    record IngestResult(int inserted, int fetchedItems, int fetchedPages, int totalCount) {}

    @PostMapping("/apt-trades")
    public ApiResponse<IngestResult> ingest(@RequestParam String regionCode,
                                            @RequestParam String dealYm) throws Exception {
        String lawdCd5 = regionCode.substring(0, 5); // (너는 util로 바꿔둔 상태면 그걸로)
        var s = ingestService.ingestMonthly(lawdCd5, dealYm);
        return ApiResponse.ok(new IngestResult(s.inserted(), s.fetchedItems(), s.fetchedPages(), s.totalCount()));
    }
}