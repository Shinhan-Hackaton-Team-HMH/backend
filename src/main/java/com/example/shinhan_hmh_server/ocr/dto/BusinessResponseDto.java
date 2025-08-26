package com.example.shinhan_hmh_server.ocr.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "사업자 등록증 1차 결과 DTO")
public class BusinessResponseDto {

    @Schema(description = "테이블 기본 ID")
    private Long biz_id;

    @Schema(description = "사업자 등록번호")
    private String biz_number;

    @Schema(description = "사업자명")
    private String biz_name;

    @Schema(description = "대표자명")
    private String owner_name;

    @Schema(description = "사업장 주소")
    private String address;

    @Schema(description = "업종 대분류")
    private String biz_type;

    @Schema(description = "업종 소분류")
    private String biz_subtype;

    public void setBiz_number(String biz_number) {
        this.biz_number = biz_number;
    }

    public void setBiz_name(String biz_name) {
        this.biz_name = biz_name;
    }

    public void setOwner_name(String owner_name) {
        this.owner_name = owner_name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setBiz_type(String biz_type) {
        this.biz_type = biz_type;
    }

    public void setBiz_subtype(String biz_subtype) {
        this.biz_subtype = biz_subtype;
    }

    public BusinessResponseDto(Long biz_id, String biz_number, String biz_name,
                               String owner_name, String address,
                               String biz_type, String biz_subtype) {
        this.biz_id = biz_id;
        this.biz_number = biz_number;
        this.biz_name = biz_name;
        this.owner_name = owner_name;
        this.address = address;
        this.biz_type = biz_type;
        this.biz_subtype = biz_subtype;
    }
}
