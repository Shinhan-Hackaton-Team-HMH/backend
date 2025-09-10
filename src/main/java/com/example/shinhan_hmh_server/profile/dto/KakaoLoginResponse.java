package com.example.shinhan_hmh_server.profile.dto;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class KakaoLoginResponse {
    private String userId;
    private AdvertisingProgressStep progressStep;
    private Long bizId;
    private Long campaignId;
}
