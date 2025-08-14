package com.example.shinhan_hmh_server.Image.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BusinessResponseDto {
    private String number;
    private String name;
    private String address;
    private String businessType;
}
