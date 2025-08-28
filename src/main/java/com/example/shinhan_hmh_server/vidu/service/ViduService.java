package com.example.shinhan_hmh_server.vidu.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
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

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ViduService {

    private final ViduRepository viduRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    private static final String VIDU_URL = "https://api.vidu.com/ent/v2/template2video";
    private final RestTemplate restTemplate;

    @Value("${vidu.api-key}")
    private String apiKey;

    @Value("${vidu.callback-url}")
    private String callbackUrlBase;

    public List<JsonNode> createVideoFromUploadedImages(Long userId, List<MultipartFile> files) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found: " + userId));

        List<JsonNode> results = new ArrayList<>();
        List<String> templates = List.of("orbit", "orbit_dolly", "zoom_in");

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            String template = templates.get(i % templates.size());

            // S3 업로드
            String imageUrl = s3Service.uploadFile(file);

            // DB 저장
            ViduEntity entity = new ViduEntity();
            entity.setUser(user);
            entity.setImageTemplate((long) i);
            entity.setImgUrl(imageUrl);
            entity.setTemplate(template);
            viduRepository.save(entity);

            // Vidu 요청
            ViduRequestDto body = new ViduRequestDto();
            body.setTemplate(template);
            body.setImages(List.of(imageUrl)); // 단일 이미지
            body.setPrompt("This image will be turned into a promotional video for actual digital out-of-home (DOOH) advertising");
            body.setSeed(0);
            body.setCallbackUrl(callbackUrlBase + "/api/vidu/callback");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Token " + apiKey);

            HttpEntity<ViduRequestDto> entityRequest = new HttpEntity<>(body, headers);
            ResponseEntity<JsonNode> res = restTemplate.postForEntity(VIDU_URL, entityRequest, JsonNode.class);

            // taskId 저장
            String taskId = res.getBody().path("task_id").asText(null);
            entity.setTaskId(taskId);
            viduRepository.save(entity);

            results.add(res.getBody()); // 응답 저장
        }
        return results;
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

        try (InputStream in = new URL(viduUrl).openStream()) {
            // 1. AWS S3에 업로드
            String fileName = "vidu/video_" + UUID.randomUUID() + ".mp4";
            String s3Url = s3Service.upload(in, fileName, "video/mp4");

            // 2. DB 업데이트
            List<ViduEntity> entities = viduRepository.findByTaskId(taskId);
            for (ViduEntity entity : entities) {
                entity.setVideoUrl(s3Url);
                viduRepository.save(entity);
            }

            log.info("S3에 업로드 완료 및 DB 저장: {}", s3Url);

        } catch (IOException e) {
            log.error("Vidu 영상 다운로드 실패", e);
        }
    }
}