package com.example.shinhan_hmh_server.temporary.dto;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class CampaignResponseDto {

    private AdvertisingProgressStep progressStep;

    private Long campaignId;

    private String cityProvince; // 시/도

    private String cityCountryDistrict; // 시/군/구

    private LocalDateTime startDate;   // 시작일

    private LocalDateTime endDate;     // 종료일

    private int budget;    // 예산
}
