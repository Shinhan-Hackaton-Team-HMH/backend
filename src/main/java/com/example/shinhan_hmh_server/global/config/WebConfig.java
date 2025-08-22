package com.example.shinhan_hmh_server.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebMvc
@ConfigurationProperties(prefix = "custom")
public class WebConfig implements WebMvcConfigurer {

    private List<String> serverUrls = new ArrayList<>();

    public void setServerUrls(List<String> serverUrls) {
        this.serverUrls = serverUrls;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = serverUrls.stream()
                .filter(url -> url != null && !url.isBlank()) // 빈 값 제거
                .toArray(String[]::new);

        registry.addMapping("/**")
                .allowedOrigins(origins) // 4개 전부 허용
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}