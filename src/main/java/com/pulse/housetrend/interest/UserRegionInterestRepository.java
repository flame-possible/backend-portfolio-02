package com.pulse.housetrend.interest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRegionInterestRepository extends JpaRepository<UserRegionInterest, Long> {
    Optional<UserRegionInterest> findByUserIdAndRegionCode(String userId, String regionCode);
    List<UserRegionInterest> findByUserIdOrderByCreatedAtDesc(String userId);
    boolean existsByUserIdAndRegionCode(String userId, String regionCode);
    void deleteByUserIdAndRegionCode(String userId, String regionCode);
}
