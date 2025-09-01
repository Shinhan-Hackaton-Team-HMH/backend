package com.example.shinhan_hmh_server.temporary.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.temporary.dto.CampaignRequestDto;
import com.example.shinhan_hmh_server.temporary.dto.CampaignResponseDto;
import com.example.shinhan_hmh_server.temporary.service.TemporaryStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/temporary/storage")
@Tag(name = "temporary_Storage", description = "임시저장")
@RequiredArgsConstructor
public class TemporaryController {

    private final TemporaryStorageService temporaryStorageService;

    @Operation(summary = "AdvertisingProgressStep = BUSINESS_REGISTERED", description = "1단계. 사업자 등록증 단계까지 완료한 사람")
    @GetMapping("/business/{userId}")
    public ApiResponse<BusinessUpdateRequestDto> business(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
    ) {
        BusinessUpdateRequestDto dto = temporaryStorageService.getBusinessInfo(userId);
        return ApiResponse.success(dto);
    }

    @Operation(summary = "AdvertisingProgressStep = BUSINESS_REGISTERED", description = "2단계. 광고 청약 데이터 서버에 보내기")
    @PostMapping("/campaign/setup/{businessId}/{userId}")
    public ResponseEntity<ApiResponse<?>> campaignSetup(
            @Parameter(description = "사업자등록증") @PathVariable Long businessId,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "광고 청약 정보") @RequestBody CampaignRequestDto request
    ) {
        temporaryStorageService.createCampaign(businessId, request);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "AdvertisingProgressStep = BUSINESS_REGISTERED", description = "2단계. 광고 청약 단계까지 완료한 사람")
    @GetMapping("/campaign/data/{businessId}/{userId}")
    public ApiResponse<CampaignResponseDto> campaignSetupData(
            @Parameter(description = "사업자등록증") @PathVariable Long businessId,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
    ) {
        CampaignResponseDto dto = temporaryStorageService.getCampaignSetupData(userId);
        return ApiResponse.success(dto);
    }
}
