package com.example.shinhan_hmh_server.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
public class SwaggerConfig {

    @Value("${custom.server-url}")
    private String serverUrl;

    @Bean
    public OpenAPI openAPI() {
        Server server = new Server();
        server.setUrl("serverUrl");
        server.setDescription("AWS EC2 Server");
        log.info("SwaggerConfig 접속");

        Info info = new Info()
                .title("Shinhan HMH API")
                .description("API Documentation")
                .version("1.0.0");
        log.info("log.info 접속");

        return new OpenAPI()
                .info(info)
                .servers(List.of(server));
    }

}
