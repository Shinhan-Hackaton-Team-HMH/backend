package com.example.shinhan_hmh_server.global.config;


import com.example.shinhan_hmh_server.global.NullToEmptyStringSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObjectMapperConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // null String을 ""로 직렬화하는 커스텀 serializer 등록
        SimpleModule module = new SimpleModule();
        module.addSerializer(String.class, new NullToEmptyStringSerializer());
        mapper.registerModule(module);

        return mapper;
    }
}