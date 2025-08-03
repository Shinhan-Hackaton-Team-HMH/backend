package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.S3Service;
import com.example.shinhan_hmh_server.Image.domain.ImageEntity;
import com.example.shinhan_hmh_server.Image.dto.ImageDto;
import com.example.shinhan_hmh_server.Image.repository.ImageRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/image")
@RequiredArgsConstructor
@Tag(name = "Image", description = "ImageTest API")
public class ImageController {

    private final S3Service s3Service;
    private final ImageRepository imageRepository;

    @PostMapping("/upload")
    public ResponseEntity<List<ImageDto>> uploadImages(@RequestParam("files") List<MultipartFile> files) {

        List<ImageDto> imageDtos = new ArrayList<>();


        for (MultipartFile file : files) {
            // 1. S3에 업로드 후 URL 받기
            String imageUrl = s3Service.uploadFile(file);

            // 2. DB 저장
            ImageEntity imageEntity = new ImageEntity();
            imageEntity.setUrl(imageUrl);
            imageRepository.save(imageEntity);

            // 3. DTO로 변환
            ImageDto dto = new ImageDto(imageEntity.getId(), imageEntity.getUrl());
            imageDtos.add(dto);
        }

        return ResponseEntity.ok(imageDtos);
    }

    @GetMapping("/swagger")
    public String swagger() {
        log.info("swagger 접속 성공");
        return "swagger";
    }
}
