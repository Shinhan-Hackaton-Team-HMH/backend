package com.example.shinhan_hmh_server.temporary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CampaignBudgetRequestDto {

    private String deviceType;      // 기기종류

    private String deviceCount;     // 기기대수

    private List<String> exposureTimeSlots;     // 광고 노출 시간대

    private String exposureCount;   // 광고 송출 횟수

    private String campaignBudget;  // 광고 집행 예산

    private boolean premium;        // 프리미엄 영상 여부
}
