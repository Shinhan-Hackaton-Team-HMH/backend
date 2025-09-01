package com.example.shinhan_hmh_server.temporary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class NaverPlaceResponseDto {
    private String naverPlaceUrl;   // 네이버 플레이스 url

    private String keyword;   // 가게 키워드

    private String description; // 가게 정보
}
