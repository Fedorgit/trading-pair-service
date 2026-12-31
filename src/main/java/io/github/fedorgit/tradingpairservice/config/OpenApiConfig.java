package io.github.fedorgit.tradingpairservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tradingPairOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trading Pair Service API")
                        .description("REST API for tracking cryptocurrency trading pair prices, history, averages, and trends")
                        .version("v1.0.0")
                );
    }
}
