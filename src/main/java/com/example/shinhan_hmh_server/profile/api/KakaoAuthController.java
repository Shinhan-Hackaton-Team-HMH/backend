package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.profile.dto.KakaoLoginResponse;
import com.example.shinhan_hmh_server.profile.service.KakaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Kakao", description = "카카오")
public class KakaoAuthController {

    private final KakaoService kakaoService;

    // 인가 코드를 이용해 토큰을 받고, 해당 토큰으로 사용자 정보를 이용하여 서비스에 회원가입
    @Operation(summary = "카카오로그인", description = "간편가입 & 로그인")
    @GetMapping("/callback/kakao")
    public ResponseEntity<KakaoLoginResponse> handleDirectCallback(
            @Parameter(description = "카카오 인가 code") @RequestParam("code") String code) throws IOException  {

        KakaoLoginResponse response = kakaoService.loginWithKakao(code);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "백엔드 카카오로그인 테스트", description = "code 받는 컨트롤러")
    @GetMapping("/callback")
    public void test(@RequestParam("code") String code) {
        log.info("code={}", code);
    }

}