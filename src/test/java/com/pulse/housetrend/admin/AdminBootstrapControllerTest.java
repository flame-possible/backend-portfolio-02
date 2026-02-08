package com.pulse.housetrend.admin;

import com.pulse.housetrend.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;


import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminBootstrapController.class)
@Import(GlobalExceptionHandler.class)
class AdminBootstrapControllerTest {

    @Autowired MockMvc mvc;

    @MockitoBean
    AdminBootstrapService service;

    @Test
    void bootstrap_invalidRange_returns400() throws Exception {
        mvc.perform(post("/api/v1/admin/bootstrap/apt-monthly")
                        .param("regionCode", "1168010100")
                        .param("fromYm", "202412")
                        .param("toYm", "202401"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));

        // 검증 실패면 서비스가 호출되면 안 됨
        verify(service, never()).bootstrapAptMonthly(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void bootstrap_invalidRegionCode_returns400() throws Exception {
        mvc.perform(post("/api/v1/admin/bootstrap/apt-monthly")
                        .param("regionCode", "ABC")      // 패턴 실패
                        .param("fromYm", "202401")
                        .param("toYm", "202402"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));

        verify(service, never()).bootstrapAptMonthly(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
