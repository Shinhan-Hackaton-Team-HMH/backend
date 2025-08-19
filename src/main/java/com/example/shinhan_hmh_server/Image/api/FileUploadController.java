package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.OCRService;
import com.example.shinhan_hmh_server.global.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/upload")
public class FileUploadController {

    private final OCRService ocrService;

    @PostMapping("/image")
    public ResponseEntity<ApiResponse<String>> uploadImageToGCS(@RequestParam("file") MultipartFile file) {
        try {
            // 이미지 업로드 성공
            String imageUrl = ocrService.uploadFile(file);

            // 업로드된 이미지 url 받아서 OCR 실행
            String extractedText = ocrService.extractTextFromImageUrl(imageUrl);

            ApiResponse<String> response = new ApiResponse<>("업로드 및 OCR 성공", extractedText);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("GCS 업로드 실패", e);
            ApiResponse<String> errorResponse = new ApiResponse<>("업로드 실패", null);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

}