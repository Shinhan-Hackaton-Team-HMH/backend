package com.example.shinhan_hmh_server.Image.dto;

import lombok.Data;

import java.util.List;

@Data
public class ImageTextRequestDto {
    private List<ImageRequestDto> images;
}
