package com.example.shinhan_hmh_server.vidu.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ViduRequestDto {
    private String template;
    private String callbackUrl;
    private List<String> images;
    private String prompt;
    private Integer seed;
}
