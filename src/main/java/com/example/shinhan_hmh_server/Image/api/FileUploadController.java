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
            String imageUrl = ocrService.uploadFile(file);
            ApiResponse<String> response = new ApiResponse<>("업로드 성공", imageUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("GCS 업로드 실패", e);
            ApiResponse<String> errorResponse = new ApiResponse<>("업로드 실패", null);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

}