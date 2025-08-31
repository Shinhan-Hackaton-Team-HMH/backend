package com.example.shinhan_hmh_server.template.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImageResponseDto {
    @Schema(description = "이미지 url")
    private String ImgUrl;

    @Schema(description = "비디오 템플릿")
    private Long imageTemplate;
}
