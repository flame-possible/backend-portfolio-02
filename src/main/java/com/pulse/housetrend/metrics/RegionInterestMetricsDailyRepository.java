package com.pulse.housetrend.metrics;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RegionInterestMetricsDailyRepository
        extends JpaRepository<RegionInterestMetricsDaily, RegionInterestMetricsDailyId> {

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO region_interest_metrics_daily(metric_date, region_code, interest_add_count, interest_remove_count)
        VALUES (:date, :regionCode, 1, 0)
        ON DUPLICATE KEY UPDATE interest_add_count = interest_add_count + 1
        """, nativeQuery = true)
    int upsertAdd(@Param("date") LocalDate date, @Param("regionCode") String regionCode);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO region_interest_metrics_daily(metric_date, region_code, interest_add_count, interest_remove_count)
        VALUES (:date, :regionCode, 0, 1)
        ON DUPLICATE KEY UPDATE interest_remove_count = interest_remove_count + 1
        """, nativeQuery = true)
    int upsertRemove(@Param("date") LocalDate date, @Param("regionCode") String regionCode);

    interface RegionInterestAggWithName {
        String getRegionCode();
        String getFullName();
        long getValue();
    }

    @Query("""
    select m.id.regionCode as regionCode,
           r.fullName as fullName,
           sum(m.interestAddCount) as value
    from RegionInterestMetricsDaily m
    join Region r on r.regionCode = m.id.regionCode
    where m.id.metricDate between :from and :to
    group by m.id.regionCode, r.fullName
    order by sum(m.interestAddCount) desc
""")
    List<RegionInterestAggWithName> topInterestAddsWithName(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable
    );

}