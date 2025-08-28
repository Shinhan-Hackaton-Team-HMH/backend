package com.example.shinhan_hmh_server.vidu.dto;

import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoResponseDto {
    private String videoUrl;
    private List<ImageResponseDto> images;
}
