package com.miaopin.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI miaopinOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI秒聘 API")
                        .description("AI秒聘后端接口文档（Phase 0 skeleton）")
                        .version("0.1.0")
                        .contact(new Contact().name("miaopin-team")));
    }
}
