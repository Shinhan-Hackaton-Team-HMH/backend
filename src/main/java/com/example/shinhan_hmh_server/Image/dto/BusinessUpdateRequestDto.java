package com.example.shinhan_hmh_server.Image.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "사업자 등록증 2차 DTO")
public class BusinessUpdateRequestDto {

    @Schema(description = "사업자 등록번호")
    private String biz_number;   // 사업자 등록번호

    @Schema(description = "사업자명")
    private String biz_name;     // 사업자명

    @Schema(description = "대표자명")
    private String owner_name;   // 대표자명

    @Schema(description = "사업장 주소")
    private String address;      // 사업장 주소

    @Schema(description = "업종 대분류")
    private String biz_type;     // 업종 대분류

    @Schema(description = "업종 소분류")
    private String biz_subtype;  // 업종 소분류
}
