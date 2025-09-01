package com.example.shinhan_hmh_server.temporary.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class CampaignRequestDto {

    private String cityProvince; // 시/도

    private String cityCountryDistrict; // 시/군/구

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;   // 시작일

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;     // 종료일

    private int budget;    // 예산
}
