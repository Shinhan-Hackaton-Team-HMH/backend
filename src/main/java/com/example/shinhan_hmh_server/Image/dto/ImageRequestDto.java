package com.example.shinhan_hmh_server.Image.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImageRequestDto {
    private String url;
    private Long imageTemplate;
    private String adText;
}
