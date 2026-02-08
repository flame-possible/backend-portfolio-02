package com.pulse.housetrend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String USER_ID_HEADER = "X-USER-ID";

    @Bean
    public OpenAPI openAPI() {
        // apiKey 방식으로 헤더를 Authorize에 띄움
        SecurityScheme userIdScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(USER_ID_HEADER)
                .description("테스트용 사용자 식별자 (예: test-user)");

        return new OpenAPI()
                .info(new Info()
                        .title("HouseTrend API")
                        .description("공공데이터(아파트 실거래가) 기반 관심/통계 API")
                        .version("v1"))
                .schemaRequirement(USER_ID_HEADER, userIdScheme);
    }
}
