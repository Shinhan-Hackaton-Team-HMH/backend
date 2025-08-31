package com.example.shinhan_hmh_server.ocr.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.Service.OCRService;
import com.example.shinhan_hmh_server.ocr.dto.BusinessResponseDto;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Business", description = "사업자등록증")
@RequestMapping("/api/upload")
public class BusinessController {

    private final OCRService ocrService;
    private final IdObfuscator idObfuscator;

    // 처음 사업자 등록증 업로드 후, DB에 url + user_id 저장
    @Operation(summary = "사업자 등록증 1차")
    @PostMapping(value = "/image/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BusinessResponseDto>> uploadImageToGCS(
            @Parameter(description = "사업자등록증") @RequestPart("file") MultipartFile file,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId) {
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
    @Operation(summary = "사업자 등록증 2차")
    @PatchMapping("/businesses/{businessId}")
    public ResponseEntity<ApiResponse<BusinessUpdateResponseDto>> updateBusiness(
            @Parameter(description = "사업자등록증") @PathVariable Long businessId,
            @Parameter(description = "암호화된 유저 ID") @RequestParam("userId") String userId,
            @RequestBody BusinessUpdateRequestDto request) {
        try {

            long decodedUserId = idObfuscator.decode(userId);

            BusinessUpdateResponseDto response = ocrService.updateBusinessAndCheckDeliberation(
                    decodedUserId, businessId, request
            );

            return ResponseEntity.ok(new ApiResponse<>("저장 성공", response));
        } catch (Exception e) {
            log.error("사업자 등록증 업데이트 실패", e);
            return ResponseEntity.internalServerError().body(new ApiResponse<>("저장 실패", null));
        }
    }

}