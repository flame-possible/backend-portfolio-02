package com.pulse.housetrend.common.exception;

public enum ErrorCode {
    INVALID_REQUEST("INVALID_REQUEST", "요청이 올바르지 않습니다."),
    REGION_NOT_FOUND("REGION_NOT_FOUND", "지역을 찾을 수 없습니다."),
    INTEREST_ALREADY_EXISTS("INTEREST_ALREADY_EXISTS", "이미 관심 등록된 지역입니다."),
    INTEREST_NOT_FOUND("INTEREST_NOT_FOUND", "관심 등록 내역이 없습니다."),
    INTERNAL_ERROR("INTERNAL_ERROR", "서버 오류가 발생했습니다."),
    EXTERNAL_API_TIMEOUT("EXTERNAL_API_TIMEOUT", "외부 API 응답이 지연되었습니다."),
    EXTERNAL_API_ERROR("EXTERNAL_API_ERROR", "외부 API 호출에 실패했습니다.");


    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String code() { return code; }
    public String message() { return message; }
}