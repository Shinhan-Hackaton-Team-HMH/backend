package com.example.shinhan_hmh_server.vidu.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.template.service.S3Service;
import com.example.shinhan_hmh_server.vidu.domain.ViduEntity;
import com.example.shinhan_hmh_server.vidu.dto.ViduRequestDto;
import com.example.shinhan_hmh_server.vidu.dto.VideoResponseDto;
import com.example.shinhan_hmh_server.vidu.repository.ViduRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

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

    public JsonNode createVideoFromUploadedImages(Long userId, List<MultipartFile> files) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found: " + userId));
        List<ViduEntity> viduEntities = viduImageUpdate(userId, files);

        // 2. 이미지 URL만 추출
        List<String> imageUrls = viduEntities.stream()
                .map(ViduEntity::getImgUrl)
                .toList();

        // 3. 비두 요청 DTO 구성
        ViduRequestDto body = new ViduRequestDto();
        body.setTemplate("orbit");
        body.setImages(imageUrls);
        body.setPrompt("This image will be turned into a promotional video for actual digital out-of-home (DOOH) advertising");
        body.setSeed(0);
        body.setCallbackUrl(callbackUrlBase + "/api/vidu/callback");

        // 4. HTTP 요청 보내기
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Token " + apiKey);

        HttpEntity<ViduRequestDto> entity = new HttpEntity<>(body, headers);
        ResponseEntity<JsonNode> res = restTemplate.postForEntity(VIDU_URL, entity, JsonNode.class);

        JsonNode responseBody = res.getBody();
        String taskId = responseBody.path("task_id").asText(null);

        log.info("VIDU status = {}", res.getStatusCode());
        log.info("VIDU response = {}", res.getBody());

        for (ViduEntity entityToUpdate : viduEntities) {
            entityToUpdate.setTaskId(taskId);
            viduRepository.save(entityToUpdate);
        }

        return res.getBody(); // JsonNode 그대로 반환
    }

    public List<ViduEntity> viduImageUpdate(Long userId, List<MultipartFile> files) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found: " + userId));

        List<ViduEntity> result = new ArrayList<>(files.size());

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);

            // S3 업로드 -> URL
            String imageUrl = s3Service.uploadFile(file);

            // 엔티티 저장 (순서 포함)
            ViduEntity entity = new ViduEntity();
            entity.setUser(user);
            entity.setImageTemplate(Long.valueOf(i));
            entity.setImgUrl(imageUrl);

            viduRepository.save(entity);
            result.add(entity);

        }
        return result;
    }
}