package com.pulse.housetrend.admin;

import com.pulse.housetrend.common.ApiResponse;
import com.pulse.housetrend.common.validation.YmRange;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/admin/bootstrap")
public class AdminBootstrapController {

    private final AdminBootstrapService service;

    public AdminBootstrapController(AdminBootstrapService service) {
        this.service = service;
    }

    // 예: POST /api/v1/admin/bootstrap/apt-monthly?regionCode=1168010100&fromYm=202401&toYm=202412
    @PostMapping("/apt-monthly")
    public ApiResponse<AdminBootstrapService.BootstrapResult> bootstrapAptMonthly(
            @RequestParam
            @Pattern(regexp="\\d{5}(\\d{5})?", message="regionCode는 5자리 또는 10자리 숫자여야 합니다.")
            String regionCode,

            @Valid @ModelAttribute YmRange range
    ) {
        var result = service.bootstrapAptMonthly(regionCode, range.fromYm(), range.toYm());
        return ApiResponse.ok(result);
    }
}
