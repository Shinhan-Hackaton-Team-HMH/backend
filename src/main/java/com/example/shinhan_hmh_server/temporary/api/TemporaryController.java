package com.example.shinhan_hmh_server.temporary.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/Temporary/Storage")
@Tag(name = "temporary_Storage", description = "임시저장")
@RequiredArgsConstructor
public class TemporaryController {

//    @Operation(summary = "AdvertisingProgressStep = BUSINESS_REGISTERED", description = "사업자 등록증 단계까지 완료한 사람")
//    @GetMapping("/business/{userId}")
//    public ApiResponse<BusinessUpdateRequestDto> business(
//            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
//    ) {
//
//
//    }
}
