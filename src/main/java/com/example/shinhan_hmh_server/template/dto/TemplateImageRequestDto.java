package com.example.shinhan_hmh_server.template.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 파이썬 서버랑 통신하는 Dto
@Getter
@Setter
@NoArgsConstructor
public class TemplateImageRequestDto {

    private Long userId;

    private Long videoTemplate;

    private Long imageTemplate;

    private String text1;

    private String text2;

    private String text3;

    private String url;
}
