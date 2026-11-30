package edu.handong.sugang.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("모수 - 모의 수강신청 API")
                .description("14주차 로그인 적용 전까지 X-User-Role(STUDENT/PROFESSOR), X-User-Id 헤더로 사용자를 구분합니다.")
                .version("v1"));
    }
}
