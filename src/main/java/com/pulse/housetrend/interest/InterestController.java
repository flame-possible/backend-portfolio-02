package com.pulse.housetrend.interest;

import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.config.OpenApiConfig;
import com.pulse.housetrend.interest.dto.InterestedRegionDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@Validated
@SecurityRequirement(name = OpenApiConfig.USER_ID_HEADER)
@RestController
@RequestMapping("/api/v1/interests/regions")
public class InterestController {

    private final InterestService interestService;

    public InterestController(InterestService interestService) {
        this.interestService = interestService;
    }

    record AddReq(
            @NotBlank(message="regionCode는 필수입니다.")
            @Pattern(regexp="\\d{10}", message="regionCode는 10자리 숫자여야 합니다.")
            String regionCode
    ) {}

    @Operation(summary = "관심 지역 등록", description = "사용자의 관심 지역을 등록합니다. (멱등 처리)")
    @PostMapping
    public ApiResponse<Void> add(
            @RequestHeader("X-USER-ID")
            @NotBlank(message="X-USER-ID는 필수입니다.")
            @Size(max=50, message="X-USER-ID는 50자 이하여야 합니다.")
            String userId,

            @Valid @RequestBody AddReq req
    ) {
        interestService.addInterest(userId, req.regionCode());
        return ApiResponse.ok();
    }

    @Operation(summary = "관심 지역 해제", description = "사용자의 관심 지역을 해제합니다. (멱등 처리)")
    @DeleteMapping("/{regionCode}")
    public ApiResponse<Void> remove(@RequestHeader("X-USER-ID") String userId,
                                    @PathVariable String regionCode) {
        interestService.removeInterest(userId, regionCode);
        return ApiResponse.ok();
    }

    @Operation(summary = "내 관심 지역 목록", description = "사용자가 관심 등록한 지역 목록을 조회합니다.")
    @GetMapping
    public ApiResponse<List<InterestedRegionDto>> myList(@RequestHeader("X-USER-ID") String userId) {
        return ApiResponse.ok(interestService.myInterestedRegions(userId));
    }
}