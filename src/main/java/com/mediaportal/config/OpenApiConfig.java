package com.mediaportal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mediaPortalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Media Portal CMS API")
                        .description("API системы управления контентом мультиформатного медиапортала: "
                                + "статьи, видео и подкасты с эпизодами.")
                        .version("v1"));
    }
}
