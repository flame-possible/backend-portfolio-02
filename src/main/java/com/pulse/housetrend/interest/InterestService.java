package com.pulse.housetrend.interest;

import com.pulse.housetrend.common.exception.ApiException;
import com.pulse.housetrend.common.exception.ErrorCode;
import com.pulse.housetrend.interest.dto.InterestedRegionDto;
import com.pulse.housetrend.metrics.RegionInterestMetricsDaily;
import com.pulse.housetrend.metrics.RegionInterestMetricsDailyId;
import com.pulse.housetrend.metrics.RegionInterestMetricsDailyRepository;
import com.pulse.housetrend.region.Region;
import com.pulse.housetrend.region.RegionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InterestService {

    private final UserRegionInterestRepository interestRepository;
    private final RegionInterestMetricsDailyRepository metricsRepository;
    private final RegionRepository regionRepository;

    public InterestService(UserRegionInterestRepository interestRepository,
                           RegionInterestMetricsDailyRepository metricsRepository,
                           RegionRepository regionRepository) {
        this.interestRepository = interestRepository;
        this.metricsRepository = metricsRepository;
        this.regionRepository = regionRepository;
    }

    private LocalDate todayKst() {
        return LocalDate.now(ZoneId.of("Asia/Seoul"));
    }

    @Transactional
    public void addInterest(String userId, String regionCode) {
        // 지역 존재 검증
        regionRepository.findById(regionCode)
                .orElseThrow(() -> new ApiException(ErrorCode.REGION_NOT_FOUND));

        // 이미 있으면 멱등 처리(중복 등록해도 1번만 반영)
        if (interestRepository.existsByUserIdAndRegionCode(userId, regionCode)) return;

        interestRepository.save(new UserRegionInterest(userId, regionCode));

        metricsRepository.upsertAdd(todayKst(), regionCode);
    }

    @Transactional
    public void removeInterest(String userId, String regionCode) {
        // 없으면 멱등 처리
        if (!interestRepository.existsByUserIdAndRegionCode(userId, regionCode)) return;

        interestRepository.deleteByUserIdAndRegionCode(userId, regionCode);

        metricsRepository.upsertRemove(todayKst(), regionCode);

    }

    @Transactional(readOnly = true)
    public List<InterestedRegionDto> myInterestedRegions(String userId) {
        // 1) 내 관심 목록(최신순)
        var interests = interestRepository.findByUserIdOrderByCreatedAtDesc(userId);

        // 2) regionCode만 뽑기
        List<String> regionCodes = interests.stream()
                .map(UserRegionInterest::getRegionCode)
                .toList();

        if (regionCodes.isEmpty()) return List.of();

        // 3) regions를 한 번에 조회
        List<Region> regions = regionRepository.findAllById(regionCodes);

        // 4) Map으로 변환 (regionCode -> fullName)
        Map<String, String> codeToName = regions.stream()
                .collect(Collectors.toMap(Region::getRegionCode, Region::getFullName));

        // 5) 관심 순서를 유지하면서 DTO로 조립
        List<InterestedRegionDto> result = new ArrayList<>();
        for (String code : regionCodes) {
            String name = codeToName.getOrDefault(code, code); // 혹시 지역이 없으면 코드라도
            result.add(new InterestedRegionDto(code, name));
        }
        return result;
    }
}