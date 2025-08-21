package com.example.shinhan_hmh_server.Image.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "사업자 등록증 1차 결과 DTO")
public class BusinessResponseDto {

    @Schema(description = "테이블 기본 ID")
    private Long biz_id;

    @Schema(description = "사업자 등록번호")
    private String biz_number; //사업자 등록번호

    @Schema(description = "사업자명")
    private String biz_name; // 사업자명

    @Schema(description = "대표자명")
    private String owner_name;  // 대표자명

    @Schema(description = "사업장 주소")
    private String address; // 사업장 주소

    @Schema(description = "업종 대분류")
    private String biz_type; // 업종 대분류

    @Schema(description = "업종 소분류")
    private String biz_subtype; // 업종 소분류
}
