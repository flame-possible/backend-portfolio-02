package com.pulse.housetrend.common.validation;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class YmRangeTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void fromGreaterThanTo_invalid() {
        YmRange range = new YmRange("202412", "202401");
        var violations = validator.validate(range);

        assertThat(violations)
                .anyMatch(v -> v.getMessage().contains("이전(또는 동일)"));
    }

    @Test
    void over24Months_invalid() {
        YmRange range = new YmRange("202201", "202401"); // 25개월(포함)
        var violations = validator.validate(range);

        assertThat(violations)
                .anyMatch(v -> v.getMessage().contains("최대 24개월"));
    }

    @Test
    void validRange_ok() {
        YmRange range = new YmRange("202401", "202412");
        var violations = validator.validate(range);

        assertThat(violations).isEmpty();
    }
}
