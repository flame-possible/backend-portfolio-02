package com.pulse.housetrend.apt;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "apt_trade_raw",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_trade",
                columnNames = {"lawd_cd5","deal_year","deal_month","deal_day","apt_name","deal_amount"}
        )
)
public class AptTradeRaw {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="lawd_cd5", length=5, nullable=false)
    private String lawdCd5;

    @Column(name="deal_ym", length=6, nullable=false)
    private String dealYm;

    @Column(name="deal_amount", nullable=false)
    private int dealAmount;

    @Column(name="deal_year", nullable=false)
    private int dealYear;

    @Column(name="deal_month", nullable=false)
    private int dealMonth;

    @Column(name="deal_day", nullable=false)
    private int dealDay;

    @Column(name="apt_name", length=100, nullable=false)
    private String aptName;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected AptTradeRaw() {}

    public AptTradeRaw(String lawdCd5, String dealYm, int dealAmount,
                       int dealYear, int dealMonth, int dealDay,
                       String aptName) {
        this.lawdCd5 = lawdCd5;
        this.dealYm = dealYm;
        this.dealAmount = dealAmount;
        this.dealYear = dealYear;
        this.dealMonth = dealMonth;
        this.dealDay = dealDay;
        this.aptName = aptName;
    }
}