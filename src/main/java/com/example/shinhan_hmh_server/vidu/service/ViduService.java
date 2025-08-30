package com.example.shinhan_hmh_server.vidu.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.template.domain.TemplateImageEntity;
import com.example.shinhan_hmh_server.template.repository.TemplateRepository;
import com.example.shinhan_hmh_server.template.service.S3Service;
import com.example.shinhan_hmh_server.vidu.domain.ViduEntity;
import com.example.shinhan_hmh_server.vidu.dto.ViduRequestDto;
import com.example.shinhan_hmh_server.vidu.repository.ViduRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@EnableAsync
@Transactional
@RequiredArgsConstructor
public class ViduService {

    private final UserRepository userRepository;
    private final TemplateRepository templateRepository;
    private final S3Service s3Service;

    private static final String VIDU_URL = "https://api.vidu.com/ent/v2/template2video";
    private final RestTemplate restTemplate;

    @Value("${vidu.api-key}")
    private String apiKey;

    @Value("${vidu.callback-url}")
    private String callbackUrlBase;

    @Async
    public CompletableFuture<List<JsonNode>> createVideoFromUploadedImagesAsync(Long userId, List<String> imageUrls) {
        List<JsonNode> results = new ArrayList<>();
        List<String> templates = List.of("orbit", "orbit_dolly", "zoom_in");

        for (int i = 0; i < imageUrls.size(); i++) {
            String imageUrl = imageUrls.get(i);
            String template = templates.get(i % templates.size());

            // 요청 전 템플릿 및 이미지 URL 로그 출력
            log.info("[VIDU 요청] 템플릿: {}, 이미지 URL: {}", template, imageUrl);

            ViduRequestDto body = new ViduRequestDto();
            body.setTemplate(template);
            body.setImages(List.of(imageUrl));  // 이미지 URL 배열 전달
            body.setPrompt("This image will be turned into a promotional video for actual digital out-of-home (DOOH) advertising");
            body.setSeed(0);
            body.setCallbackUrl(callbackUrlBase + "/api/vidu/callback");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Token " + apiKey);

            HttpEntity<ViduRequestDto> entityRequest = new HttpEntity<>(body, headers);

            // Vidu API에 요청 보내기
            ResponseEntity<JsonNode> res = restTemplate.postForEntity(VIDU_URL, entityRequest, JsonNode.class);

            JsonNode responseBody = res.getBody();
            String taskId = responseBody.path("task_id").asText(null);

            TemplateImageEntity entity = templateRepository.findByUserUserIdAndImgUrl(userId, imageUrl)
                    .orElse(null);

            entity.setTaskId(taskId);
            templateRepository.save(entity);

            results.add(responseBody);
        }
        return CompletableFuture.completedFuture(results);
    }


    @Transactional
    public void handleViduCallback(JsonNode payload) {
        String taskId = payload.path("id").asText(null);
        String state = payload.path("state").asText(null);

        if (!"success".equals(state)) {
            log.info("상태: {}", state);
            return;
        }

        JsonNode creations = payload.path("creations");
        if (!creations.isArray() || creations.isEmpty()) {
            log.warn("creations 배열이 비었거나 없음");
            return;
        }

        String viduUrl = creations.get(0).path("url").asText(null);
        if (viduUrl == null) {
            log.warn("videoUrl이 creations 안에 없음");
            return;
        }

        log.info("Vidu 영상 URL: {}", viduUrl);

        // 비디오 URL을 DB에 저장
        List<TemplateImageEntity> entities = templateRepository.findByTaskId(taskId);
        for (TemplateImageEntity entity : entities) {
            entity.setViduUrl(viduUrl);  // S3 URL을 `viduUrl`에 저장
            templateRepository.save(entity);
        }

        log.info("S3에 비디오 업로드 완료 및 DB 저장: {}", viduUrl);

    }
}