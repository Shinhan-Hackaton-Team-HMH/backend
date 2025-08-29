package com.example.shinhan_hmh_server.vidu.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.template.dto.ImageRequestDto;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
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
    public ResponseEntity<List<JsonNode>> uploadImages(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "업로드할 이미지 파일들") @RequestPart("files") List<MultipartFile> files) {

        long decodedUserId = idObfuscator.decode(userId);
        List<JsonNode> videoResponse = viduService.createVideoFromUploadedImages(decodedUserId, files);

        return ResponseEntity.ok(videoResponse);
    }

    @Operation(summary = "Vidu Callback API")
    @PostMapping("/callback")
    public ResponseEntity<Void> receiveViduCallback(@RequestBody JsonNode payload) {

        viduService.handleViduCallback(payload);
        return ResponseEntity.ok().build();
    }
}
