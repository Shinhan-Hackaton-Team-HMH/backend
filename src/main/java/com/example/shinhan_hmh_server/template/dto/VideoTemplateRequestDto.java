package com.example.shinhan_hmh_server.template.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VideoTemplateRequestDto {
    private String bgUrl;
    private Long bizId;
    private List<TemplateImageRequestDto> items;
}
