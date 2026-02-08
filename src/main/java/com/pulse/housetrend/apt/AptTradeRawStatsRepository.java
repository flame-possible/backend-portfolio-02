package com.pulse.housetrend.apt;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AptTradeRawStatsRepository extends Repository<AptTradeRaw, Long> {

    interface RawMonthlyAgg {
        String getYm();       // alias = ym
        int getDealCount();
        int getAvgPrice();
        int getMinPrice();
        int getMaxPrice();
    }

    @Query(value = """
        SELECT
          deal_ym AS ym,
          COUNT(*) AS dealCount,
          ROUND(AVG(deal_amount)) AS avgPrice,
          MIN(deal_amount) AS minPrice,
          MAX(deal_amount) AS maxPrice
        FROM apt_trade_raw
        WHERE lawd_cd5 = :lawdCd5
          AND deal_ym BETWEEN :fromYm AND :toYm
        GROUP BY ym
        ORDER BY ym
        """, nativeQuery = true)
    List<RawMonthlyAgg> aggregateMonthly(
            @Param("lawdCd5") String lawdCd5,
            @Param("fromYm") String fromYm,  // YYYYMM
            @Param("toYm") String toYm       // YYYYMM
    );
}
