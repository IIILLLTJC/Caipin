package com.enterprise.canteen.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI canteenOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("企业饭堂管理系统 API")
                        .description("第二阶段最小可运行骨架接口文档")
                        .version("0.0.1-SNAPSHOT")
                        .contact(new Contact().name("Codex")));
    }
}
