package com.example.shinhan_hmh_server.Image.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessResponseDto {

    private Long biz_id;

    private String biz_number; //사업자 등록번호

    private String biz_name; // 사업자명

    private String owner_name;  // 대표자명

    private String address; // 사업장 주소

    private String biz_type; // 업종 대분류

    private String biz_subtype; // 업종 소분류
}
