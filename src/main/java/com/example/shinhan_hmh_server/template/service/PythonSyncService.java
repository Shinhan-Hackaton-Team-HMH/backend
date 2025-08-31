package com.example.shinhan_hmh_server.template.service;


import com.example.shinhan_hmh_server.template.dto.VideoTemplateRequestDto;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class PythonSyncService {

    @Value("${custom.python-server-url}")
    private String serverUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Async
    public CompletableFuture<String> sendTemplateImages(VideoTemplateRequestDto templates) {
        String pythonUrl = serverUrl + "/receive-images";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<VideoTemplateRequestDto> requestEntity = new HttpEntity<>(templates, headers);

        try {
            ResponseEntity<VideoResponseDto> response = restTemplate.exchange(
                    pythonUrl,
                    HttpMethod.POST,
                    requestEntity,
                    VideoResponseDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String videoUrl = response.getBody().getUrl();
                log.info("[PythonSyncService] 응답 성공 videoUrl: {}", videoUrl);
                return CompletableFuture.completedFuture(videoUrl);
            } else {
                log.warn("[PythonSyncService] 응답 실패  status: {}, body: {}",
                        response.getStatusCode(), response.getBody());
            }

        } catch (Exception e) {
            log.error("[PythonSyncService] 파이썬 서버 통신 에러", e);
        }

        return CompletableFuture.completedFuture(null);
    }
}
