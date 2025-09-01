package com.example.shinhan_hmh_server.common;

public enum AdvertisingProgressStep {
    NOT_STARTED,
    BUSINESS_REGISTERED,        // 사업자 등록
    CAMPAIGN_SETUP,             // 광고 집행
    BUDGET_ALLOCATED,           // 광고 예산 분배
    MEDIA_UPLOADED,             // 네이버 플레이스 & 이미지 업로드
    DELIBERATION_COMPLETED;     // 심사 & 집행
}
