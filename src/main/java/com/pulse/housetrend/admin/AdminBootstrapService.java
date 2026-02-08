package com.pulse.housetrend.admin;

import com.pulse.housetrend.apt.AptTradeAggregateService;
import com.pulse.housetrend.common.exception.ApiException;
import com.pulse.housetrend.common.exception.ErrorCode;
import com.pulse.housetrend.rtms.RtmsIngestService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class AdminBootstrapService {

    private final RtmsIngestService rtmsIngestService;
    private final AptTradeAggregateService aggregateService;
    private final ReentrantLock lock = new ReentrantLock();

    public AdminBootstrapService(RtmsIngestService rtmsIngestService,
                                 AptTradeAggregateService aggregateService) {
        this.rtmsIngestService = rtmsIngestService;
        this.aggregateService = aggregateService;
    }

    public record MonthResult(
            String ym,
            int rawInserted,
            int statsRows,
            String status,
            String errorMessage
    ) {}

    public record BootstrapResult(
            String lawdCd5,
            String fromYm,
            String toYm,
            int totalRawInserted,
            int totalStatsRows,
            int failedMonths,
            List<MonthResult> months
    ) {}

    public BootstrapResult bootstrapAptMonthly(String regionCode, String fromYm, String toYm) {
        if (!lock.tryLock()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
        try {
            String lawdCd5 = regionCode.substring(0, 5); // util 쓰는 상태면 toLawdCd5(regionCode)

            List<MonthResult> months = new ArrayList<>();
            int totalRaw = 0;
            int totalStats = 0;
            int failed = 0;

            for (String ym = fromYm; ym.compareTo(toYm) <= 0; ym = nextYm(ym)) {
                try {
                    var ingest = rtmsIngestService.ingestMonthly(lawdCd5, ym);
                    int statsRows = aggregateService.aggregateMonthly(lawdCd5, ym);

                    totalRaw += ingest.inserted();
                    totalStats += statsRows;

                    months.add(new MonthResult(ym, ingest.inserted(), statsRows, "OK", null));
                } catch (Exception e) {
                    failed++;
                    months.add(new MonthResult(ym, 0, 0, "FAIL", e.getMessage()));
                }
            }

            return new BootstrapResult(lawdCd5, fromYm, toYm, totalRaw, totalStats, failed, months);

        } finally {
            lock.unlock();
        }

    }

    private static String nextYm(String ym) {
        int y = Integer.parseInt(ym.substring(0, 4));
        int m = Integer.parseInt(ym.substring(4, 6));
        m++;
        if (m == 13) { m = 1; y++; }
        return String.format("%04d%02d", y, m);
    }
}
