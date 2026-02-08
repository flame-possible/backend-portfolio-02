package com.pulse.housetrend.apt;

import com.pulse.housetrend.stats.RegionStatsMonthlyRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class AptTradeAggregateService {

    private final AptTradeAggregateRepository aggRepo;
    private final RegionStatsMonthlyRepository statsRepo;

    public AptTradeAggregateService(AptTradeAggregateRepository aggRepo,
                                    RegionStatsMonthlyRepository statsRepo) {
        this.aggRepo = aggRepo;
        this.statsRepo = statsRepo;
    }

    @Transactional
    public int aggregateMonthly(String lawdCd5, String dealYm) {
        var list = aggRepo.aggregateMonthly(lawdCd5, dealYm);
        int count = 0;

        for (var a : list) {
            statsRepo.upsertMonthly(
                    lawdCd5,
                    dealYm,
                    a.getDealCount(),
                    a.getAvgPrice(),
                    a.getMinPrice(),
                    a.getMaxPrice()
            );
            count++;
        }
        return count;
    }
}