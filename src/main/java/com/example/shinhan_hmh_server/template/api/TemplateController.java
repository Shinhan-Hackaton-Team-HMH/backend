package com.example.shinhan_hmh_server.template.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.template.dto.ImageRequestDto;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.template.service.S3Service;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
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

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/template/image")
@Tag(name = "Image", description = "광고제작")
@RequiredArgsConstructor
public class TemplateController {

    private final S3Service s3Service;
    private final ViduService viduService;
    private final IdObfuscator idObfuscator;

    // 이미지 받으면 url로 변환 후 순서랑 같이 반환하는 컨트롤러
    @Operation(summary = "이미지 업로드", description = "광고 이미지를 받아 S3에 저장하고 URL&이미지 순서 반환")
    @PostMapping(value = "/{videoTemplateId}/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ImageResponseDto>> uploadImages(
            @Parameter(description = "영상 템플릿 ID") @PathVariable Long videoTemplateId,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "업로드할 이미지 파일들") @RequestPart("files") List<MultipartFile> files)
    {
        for (MultipartFile file : files) {
            log.info("파일 이름: {}, 사이즈: {}", file.getOriginalFilename(), file.getSize());
        }

        long decodedUserId = idObfuscator.decode(userId);
        log.info("복호화된 userId = {}", decodedUserId);

        List<ImageResponseDto> imageDtos = s3Service.uploadAndSave(decodedUserId, videoTemplateId, files);
        log.info("uploadAndSave 성공적으로 끝남");

        // 이미지 URL 목록을 Vidu 요청에 사용
        List<String> imageUrls = new ArrayList<>();
        for (ImageResponseDto dto : imageDtos) {
            // getImgUrl()을 사용하여 이미지 URL을 가져옴
            imageUrls.add(dto.getImgUrl());
        }

        viduService.createVideoFromUploadedImagesAsync(decodedUserId, imageUrls);
        log.info("비동기 요청성공");

        return ResponseEntity.ok(imageDtos);
    }

    // 광고 text와 ImageRequestDto를 같이 요청받는 컨트롤러
    @Operation(summary = "템플릿 광고문구 업로드", description = "템플릿 이미지, url, 광고문구를 받아 DB 저장")
    @PostMapping("/text/{videoTemplateId}/{userId}")
    public ResponseEntity<ApiResponse<?>> uploadImageTexts(
            @Parameter(description = "영상 템플릿 ID") @PathVariable Long videoTemplateId,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "url + 이미지 순서 + 광고문구") @RequestBody List<ImageRequestDto> request)
    {
        long decodedUserId = idObfuscator.decode(userId);

        String videoUrl = s3Service.updateAdTexts(decodedUserId, videoTemplateId, request);

        if (videoUrl != null) {
            return ResponseEntity.ok(
                    new ApiResponse<>("video 업로드 성공", new VideoResponseDto(videoUrl))
            );
        } else {
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>("Flask 영상 생성/업로드 실패", null));
        }
    }

}
