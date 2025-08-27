package com.example.shinhan_hmh_server.vidu.api;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.vidu.service.ViduService;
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

    @Operation(summary = "Vidu 이미지 업로드", description = "Vidu 이미지 받기")
    @PostMapping(value = "/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ImageResponseDto>> uploadImages(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "업로드할 이미지 파일들") @RequestPart("files") List<MultipartFile> files)
    {
        for (MultipartFile file : files) {
            log.info("파일 이름: {}, 사이즈: {}", file.getOriginalFilename(), file.getSize());
        }

        long decodedUserId = idObfuscator.decode(userId);
        log.info("복호화된 userId = {}", decodedUserId);

        List<ImageResponseDto> imageDtos = viduService.viduImageUpdate(decodedUserId, files);
        log.info("uploadAndSave 성공적으로 끝남");

        return ResponseEntity.ok(imageDtos);
    }
}
