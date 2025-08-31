package com.example.shinhan_hmh_server.template.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageRequestDto {

    @Schema(description = "비디오 템플릿에서의 이미지 순서")
    private Long imageTemplate;

    @Schema(description = "이미지 url")
    private String imgUrl;

    @Schema(description = "광고 문구 1")
    private String text1;

    @Schema(description = "광고 문구 2")
    private String text2;

    @Schema(description = "광고 문구 3")
    private String text3;
}
