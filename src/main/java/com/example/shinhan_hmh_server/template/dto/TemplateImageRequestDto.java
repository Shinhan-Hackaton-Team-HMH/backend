package com.example.shinhan_hmh_server.template.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// 파이썬 서버랑 통신하는 Dto
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TemplateImageRequestDto {

    private String userId;

    private Long videoTemplate; // 영상 템플릿 번호

    private Long imageTemplate; // 템플릿에서의 이미지 순서

    private String text1;

    private String text2;

    private String text3;

    private String viduUrl;
}
