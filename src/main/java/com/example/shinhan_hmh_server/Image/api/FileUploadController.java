package com.example.shinhan_hmh_server.Image.api;

import com.example.shinhan_hmh_server.Image.Service.OCRService;
import com.example.shinhan_hmh_server.Image.dto.BusinessResponseDto;
import com.example.shinhan_hmh_server.Image.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/upload")
public class FileUploadController {

    private final OCRService ocrService;
    private final IdObfuscator idObfuscator;

    // 처음 사업자 등록증 업로드 후, DB에 url + user_id 저장
    @PostMapping("/image/{userId}")
    public ResponseEntity<ApiResponse<BusinessResponseDto>> uploadImageToGCS(@RequestParam("file") MultipartFile file, @PathVariable String userId) {
        try {

            // user_id 복호화
            long decodedUserId = idObfuscator.decode(userId);

            // 이미지 업로드, business 테이블에 user_id & 사업자 등록증 url 저장
            String imageUrl = ocrService.uploadFile(file, decodedUserId);

            // 업로드된 이미지 url 받아서 OCR 실행하고 DTO에 결과들 담기
            BusinessResponseDto businessResponse = ocrService.processAndSave(decodedUserId, imageUrl);

            ApiResponse<BusinessResponseDto> response = new ApiResponse<>("업로드 및 OCR 성공", businessResponse);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("GCS 업로드 실패", e);
            ApiResponse<BusinessResponseDto> errorResponse = new ApiResponse<>("업로드 실패", null);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    // 사업자 등록증 재확인절차
    @PatchMapping("/businesses/{businessId}")
    public ResponseEntity<ApiResponse<Void>> updateBusiness( @PathVariable Long businessId, @RequestParam("userId") String userId,  @RequestBody BusinessUpdateRequestDto request) {
        try {

            long decodedUserId = idObfuscator.decode(userId);

            ocrService.updateBusiness(decodedUserId, businessId, request);

            return ResponseEntity.ok(new ApiResponse<>("저장 성공", null));
        } catch (Exception e) {
            log.error("사업자 등록증 업데이트 실패", e);
            return ResponseEntity.internalServerError().body(new ApiResponse<>("저장 실패", null));
        }
    }

}