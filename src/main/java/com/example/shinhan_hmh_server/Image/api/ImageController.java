package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.S3Service;
import com.example.shinhan_hmh_server.Image.dto.ImageRequestDto;
import com.example.shinhan_hmh_server.Image.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/template/image")
@RequiredArgsConstructor
@Tag(name = "Image", description = "ImageTest API")
public class ImageController {

    private final S3Service s3Service;
    private final IdObfuscator idObfuscator;

    // 이미지 받으면 url로 변환 후 순서랑 같이 보내주는 컨트롤러
    @PostMapping("/{videoTemplateId}/{userId}")
    public ResponseEntity<List<ImageResponseDto>> uploadImages(@PathVariable Long videoTemplateId, @PathVariable String userId, @RequestParam("files") List<MultipartFile> files)
    {
        long decodedUserId = idObfuscator.decode(userId);
        List<ImageResponseDto> imageDtos = s3Service.uploadAndSave(decodedUserId, videoTemplateId, files);
        return ResponseEntity.ok(imageDtos);
    }


    @PostMapping("/{videoTemplateId}/{userId}/video")
    public ResponseEntity<ApiResponse<?>> uploadImageTexts(@PathVariable Long videoTemplateId, @PathVariable String userId,
            @RequestBody List<ImageRequestDto> request
    ) {
        long decodedUserId = idObfuscator.decode(userId);
        s3Service.updateAdTexts(decodedUserId, videoTemplateId, request);

        return ResponseEntity.ok(new ApiResponse<>("템플릿 이미지 저장 성공", null));
    }

    @GetMapping("/swagger")
    public String swagger() {
        log.info("swagger 접속 성공");
        return "swagger";
    }
}
