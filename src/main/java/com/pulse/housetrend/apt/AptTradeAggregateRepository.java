package com.pulse.housetrend.apt;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AptTradeAggregateRepository extends Repository<AptTradeRaw, Long> {

    interface MonthlyAgg {
        String getLawdCd5();   // lawd_cd5
        String getYm();    // YYYYMM
        int getDealCount();
        int getAvgPrice();
        int getMinPrice();
        int getMaxPrice();
    }

    @Query(value = """
        SELECT
            lawd_cd5 AS regionCode,
            deal_ym AS ym,
            COUNT(*) AS dealCount,
            ROUND(AVG(deal_amount)) AS avgPrice,
            MIN(deal_amount) AS minPrice,
            MAX(deal_amount) AS maxPrice
        FROM apt_trade_raw
        WHERE lawd_cd5 = :lawdCd5
          AND deal_ym = :dealYm
        GROUP BY lawd_cd5, deal_ym
        """, nativeQuery = true)
    List<MonthlyAgg> aggregateMonthly(
            @Param("lawdCd5") String lawdCd5,
            @Param("dealYm") String dealYm
    );
}