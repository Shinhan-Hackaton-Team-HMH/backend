package com.example.shinhan_hmh_server.global.config;

import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.util.Base64;

@Configuration
public class GcpStorageConfig {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.credentials.base64}")
    private String gcpKeyBase64;

    @Bean
    public Storage googleStorage() throws Exception {
        if (gcpKeyBase64 == null || gcpKeyBase64.isBlank()) {
            throw new IllegalStateException("환경변수가 설정되지 않음");
        }

        byte[] decodedKey = Base64.getDecoder().decode(gcpKeyBase64);

        return StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(ServiceAccountCredentials.fromStream(new ByteArrayInputStream(decodedKey)))
                .build()
                .getService();
    }
}
