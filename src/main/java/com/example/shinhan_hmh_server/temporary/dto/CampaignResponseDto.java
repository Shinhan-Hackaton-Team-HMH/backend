package com.example.shinhan_hmh_server.temporary.dto;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
public class CampaignResponseDto {

    private AdvertisingProgressStep progressStep;

    private Long campaignId;

    private String cityProvince; // 시/도

    private String cityCountryDistrict; // 시/군/구

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;   // 시작일

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;     // 종료일

    private int budget;    // 예산
}
