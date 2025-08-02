package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.S3Service;
import com.example.shinhan_hmh_server.Image.domain.ImageEntity;
import com.example.shinhan_hmh_server.Image.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/image")
@RequiredArgsConstructor
public class ImageController {

    private final S3Service s3Service;
    private final ImageRepository imageRepository;

    @PostMapping("/upload")
    public ResponseEntity<ImageEntity> uploadImage(@RequestParam("file") MultipartFile file) {
        // 1. S3에 업로드 후 URL 받기
        String imageUrl = s3Service.uploadFile(file);

        // 2. URL을 DB에 저장
        ImageEntity imageEntity = new ImageEntity();
        imageEntity.setUrl(imageUrl);
        imageRepository.save(imageEntity);

        return ResponseEntity.ok(imageEntity);
    }
}
