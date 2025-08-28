package com.example.shinhan_hmh_server.vidu.api;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.vidu.domain.ViduEntity;
import com.example.shinhan_hmh_server.vidu.repository.ViduRepository;
import com.example.shinhan_hmh_server.vidu.service.ViduService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/vidu")
@Tag(name = "Vidu", description = "Vidu 광고")
@RequiredArgsConstructor
public class ViduController {

    private final IdObfuscator idObfuscator;
    private final ViduService viduService;
    private final ViduRepository viduRepository;

    @Operation(summary = "Vidu 이미지 업로드", description = "Vidu 이미지 받기")
    @PostMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JsonNode> uploadImages(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "업로드할 이미지 파일들") @RequestPart("files") List<MultipartFile> files) {
        for (MultipartFile file : files) {
            log.info("파일 이름: {}, 사이즈: {}", file.getOriginalFilename(), file.getSize());
        }

        long decodedUserId = idObfuscator.decode(userId);
        log.info("복호화된 userId = {}", decodedUserId);

        JsonNode videoResponse = viduService.createVideoFromUploadedImages(decodedUserId, files);
        log.info("uploadAndSave 성공적으로 끝남");

        return ResponseEntity.ok(videoResponse);
    }

    @PostMapping("/callback")
    public ResponseEntity<Void> receiveViduCallback(@RequestBody JsonNode payload) {
        log.info("[Vidu Callback 수신] payload = {}", payload);

        String taskId = payload.path("id").asText(null);
        String state = payload.path("state").asText(null);


        if ("success".equals(state)) {
            JsonNode creations = payload.path("creations");
            if (creations.isArray() && creations.size() > 0) {
                String videoUrl = creations.get(0).path("url").asText(null);

                if (videoUrl != null) {
                    log.info("성공적으로 비디오 생성됨: {}", videoUrl);
                    List<ViduEntity> entities = viduRepository.findByTaskId(taskId);
                    for (ViduEntity entity : entities) {
                        entity.setVideoUrl(videoUrl);
                        viduRepository.save(entity);
                    }
                } else {
                    log.warn("videoUrl이 creations 안에 없음");
                }
            } else {
                log.warn("creations 배열이 비었거나 없음");
            }
        } else if ("failed".equals(state)) {
            String errorCode = payload.path("err_code").asText("");
            log.error("비디오 생성 실패: taskId={}, errorCode={}", taskId, errorCode);
        } else {
            log.info("상태: {}", state);
        }

        return ResponseEntity.ok().build();
    }
}
