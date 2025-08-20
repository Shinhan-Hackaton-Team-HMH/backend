package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.S3Service;
import com.example.shinhan_hmh_server.Image.dto.ImageDto;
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
    public ResponseEntity<List<ImageDto>> uploadImages( @PathVariable Long videoTemplateId, @PathVariable String userId, @RequestParam("files") List<MultipartFile> files)
    {
        long decodedUserId = idObfuscator.decode(userId);
        List<ImageDto> imageDtos = s3Service.uploadAndSave(decodedUserId, videoTemplateId, files);
        return ResponseEntity.ok(imageDtos);
    }

    @GetMapping("/swagger")
    public String swagger() {
        log.info("swagger 접속 성공");
        return "swagger";
    }
}
