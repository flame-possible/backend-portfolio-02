package com.pulse.housetrend.interest;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "user_region_interest",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_region", columnNames = {"user_id", "region_code"})
        }
)
public class UserRegionInterest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", length = 50, nullable = false)
    private String userId;

    @Column(name = "region_code", length = 20, nullable = false)
    private String regionCode;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected UserRegionInterest() {}

    public UserRegionInterest(String userId, String regionCode) {
        this.userId = userId;
        this.regionCode = regionCode;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public String getRegionCode() { return regionCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
