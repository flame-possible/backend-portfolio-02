package com.pulse.housetrend.stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegionStatsMonthlyRepository
        extends JpaRepository<RegionStatsMonthly, RegionStatsMonthlyId> {

    List<RegionStatsMonthly>
    findByIdLawdCd5AndIdHousingTypeAndIdYmBetweenOrderByIdYmAsc(
            String regionCode,
            String housingType,
            String from,
            String to
    );

    @Modifying
    @Query(value = """
    INSERT INTO region_stats_monthly
      (region_code, ym, housing_type, deal_count, avg_price, min_price, max_price)
    VALUES
      (:regionCode, :ym, 'APT', :dealCount, :avgPrice, :minPrice, :maxPrice)
    ON DUPLICATE KEY UPDATE
      deal_count = VALUES(deal_count),
      avg_price  = VALUES(avg_price),
      min_price  = VALUES(min_price),
      max_price  = VALUES(max_price)
    """, nativeQuery = true)
    void upsertMonthly(
            @Param("regionCode") String regionCode,
            @Param("ym") String ym,
            @Param("dealCount") int dealCount,
            @Param("avgPrice") int avgPrice,
            @Param("minPrice") int minPrice,
            @Param("maxPrice") int maxPrice
    );
}