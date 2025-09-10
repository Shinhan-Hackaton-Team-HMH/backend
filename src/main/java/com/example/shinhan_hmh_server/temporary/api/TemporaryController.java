package com.example.shinhan_hmh_server.temporary.api;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.temporary.dto.*;
import com.example.shinhan_hmh_server.temporary.service.TemporaryStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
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

    @Operation(summary = "AdvertisingProgressStep = CAMPAIGN_SETUP", description = "2단계. 광고 청약 데이터 보내기")
    @PatchMapping("/campaign/setup/{businessId}")
    public ResponseEntity<ApiResponse<?>> campaignSetup(
            @Parameter(description = "사업자등록증") @PathVariable Long businessId,
            @Parameter(description = "광고 청약 정보") @RequestBody CampaignRequestDto request
    ) {
        temporaryStorageService.createCampaign(businessId, request);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "AdvertisingProgressStep = CAMPAIGN_SETUP", description = "2단계. 광고 청약 단계까지 완료한 사람")
    @GetMapping("/campaign/data/{userId}")
    public ApiResponse<CampaignResponseDto> campaignSetupData(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
    ) {
        CampaignResponseDto dto = temporaryStorageService.getCampaignSetupData(userId);
        return ApiResponse.success(dto);
    }

    @Operation(summary = "AdvertisingProgressStep = BUDGET_ALLOCATED", description = "3단계. 광고 예산 분배")
    @PostMapping("/campaign/budget/{campaignId}")
    public ResponseEntity<ApiResponse<?>> campaignBudget(
            @Parameter(description = "광고 ID") @PathVariable Long campaignId,
            @Parameter(description = "광고 예산 정보") @RequestBody List<CampaignBudgetRequestDto> requestList
    ) {
        temporaryStorageService.createCampaignBudget(campaignId, requestList);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "AdvertisingProgressStep = MEDIA_UPLOADED", description = "4단계. 네이버 플레이스")
    @PostMapping("/campaign/naver/{campaignId}")
    public ResponseEntity<ApiResponse<?>> naverPlace(
            @Parameter(description = "광고 ID") @PathVariable Long campaignId,
            @Parameter(description = "네이버 플레이스 및 가게 키워드") @RequestBody NaverPlaceRequestDto request
    ) {
        temporaryStorageService.createNaverPlace(campaignId, request);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "AdvertisingProgressStep = MEDIA_UPLOADED", description = "4단계. 네이버 플레이스까지 완료한 사람")
    @GetMapping("/campaign/naver/{campaignId}")
    public ApiResponse<NaverPlaceResponseDto> naverPlaceData(
            @Parameter(description = "캠페인 ID") @PathVariable Long campaignId
    ) {
        NaverPlaceResponseDto dto = temporaryStorageService.getNaverPlaceData(campaignId);
        return ApiResponse.success(dto);
    }

    @Operation(summary = "AdvertisingProgressStep = AD_BROADCAST", description = "6단계. 집행")
    @GetMapping("/campaign/broadcast/{campaignId}")
    public ResponseEntity<ApiResponse<?>> AdBroadcast(
            @Parameter(description = "캠페인 ID") @PathVariable Long campaignId
    ) {
        temporaryStorageService.updateProgressToBroadcast(campaignId);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "유저 현황 상태 변경")
    @PostMapping("{userId}/{progressStep}")
    public ResponseEntity<ApiResponse<?>> AdBroadcast(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId,
            @Parameter(description = "상태값") @PathVariable AdvertisingProgressStep progressStep
            ) {
        log.info("받은 데이터: {}", progressStep);
        temporaryStorageService.AdvertisingProgressStepAlter(userId, progressStep);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

    @Operation(summary = "유저 상태 조회")
    @GetMapping("{userId}")
    public ResponseEntity<ApiResponse<AdvertisingResponseDto>> AdBroadcast(
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
    ) {
        AdvertisingResponseDto dto = temporaryStorageService.getAdvertisingProgressStep(userId);
        return ResponseEntity.ok(new ApiResponse<>("success", dto));
    }

}
