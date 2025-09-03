//package com.example.shinhan_hmh_server.vidu.dto;
//
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//import java.util.List;
//
//@Setter
//@Getter
//@NoArgsConstructor
//@AllArgsConstructor
//public class ViduRequestDto {
//    private String model;
//    private List<String> images;
//    private String prompt;
//    private Integer duration;
//    private Integer seed;
//    private String resolution;
//    private String callbackUrl;
//}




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
    private List<String> images;
    private String prompt;
    private Integer seed;
    private String callbackUrl;
//    private String model;
//    private Integer duration;
//    private String resolution;
}
