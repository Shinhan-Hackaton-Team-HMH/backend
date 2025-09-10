package com.example.shinhan_hmh_server.temporary.dto;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import lombok.*;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdvertisingResponseDto {
    private AdvertisingProgressStep progressStep; // 현재 상태값
}