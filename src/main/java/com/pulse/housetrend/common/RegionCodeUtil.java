package com.pulse.housetrend.common;

import com.pulse.housetrend.common.exception.ApiException;
import com.pulse.housetrend.common.exception.ErrorCode;

public final class RegionCodeUtil {
    private RegionCodeUtil() {}

    /**
     * 10자리(행정동) or 5자리(시군구) 입력을 받아서 lawdCd5를 리턴.
     */
    public static String toLawdCd5(String code) {
        if (code == null) throw new ApiException(ErrorCode.INVALID_REQUEST);

        String t = code.trim();
        // 5자리 또는 10자리 숫자만 허용
        if (!t.matches("\\d{5}(\\d{5})?")) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
        return t.substring(0, 5);
    }

    public static void requireRegionCode10(String code) {
        if (code == null || !code.trim().matches("\\d{10}")) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
    }
}
