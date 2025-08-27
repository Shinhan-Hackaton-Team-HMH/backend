package com.example.shinhan_hmh_server.template.service;


import com.example.shinhan_hmh_server.template.dto.TemplateImageRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PythonSyncService {

    @Value("${custom.python-server-url}")
    private String serverUrl;

    public String sendTemplateImages(List<TemplateImageRequestDto> templates) {
        String pythonUrl = serverUrl + "/receive-images";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<List<TemplateImageRequestDto>> requestEntity = new HttpEntity<>(templates, headers);
        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    pythonUrl,
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> body = response.getBody();
                if (body != null && body.containsKey("videoUrl")) {
                    String videoUrl = (String) body.get("videoUrl");
                    return videoUrl;
                } else {
                    log.warn("videoUrl 없음. 응답: {}", body);
                }
            } else {
                log.error("파이썬 서버 응답 실패: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("파이썬 서버 전송 실패", e);
        }

        return null;
    }
}
