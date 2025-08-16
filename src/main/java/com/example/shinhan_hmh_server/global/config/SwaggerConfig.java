package com.example.shinhan_hmh_server.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        Server server = new Server();
        server.setUrl("http://13.209.166.86:8080");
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


//    @Bean
//    public OpenAPI openAPI() {
//        Server devServer = new Server();
//        devServer.setUrl("/"); // API 서버 설정
//
//        Server prodServer = new Server();
//        prodServer.setUrl("운영 URL"); // 운영 서버 URL
//
//        Info info = new Info()
//                .title("Swagger API")
//                .version("1.0.0")
//                .description("Swagger API Description");
//
//        return new OpenAPI()
//                .components(new Components())
//                .info(info)
//                .servers(List.of(devServer, prodServer));
//    }