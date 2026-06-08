package com.development.splitbill.utils.configurations;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfiguration {
    @Bean
    public OpenAPI splitBillOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Split Bill API")
                        .description("REST API for managing shared expenses in a group.")
                        .version("1.0.0"));
    }
}
