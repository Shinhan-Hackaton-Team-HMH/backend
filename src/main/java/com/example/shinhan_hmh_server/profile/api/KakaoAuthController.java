package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoLoginResponse;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.service.KakaoService;
import com.example.shinhan_hmh_server.profile.service.UserService;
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
@Tag(name = "Kakao", description = "카카오 & 기본호출")
public class KakaoAuthController {

    private final UserService userService;
    private final KakaoService kakaoService;
    private final IdObfuscator idObfuscator;

    // 프론트엔드 기본 호출 테스트
    @Operation(summary = "프론트엔드 기본 호출 테스트")
    @GetMapping
    public ResponseEntity<ApiResponse> test() {
        log.info("프론트엔드 테스트 api 접속");

        ApiResponse apiResponse = new ApiResponse("호출 테스트 성공", null);
        return ResponseEntity.ok(apiResponse);
    }

    // 인가 코드를 이용해 토큰을 받고, 해당 토큰으로 사용자 정보를 이용하여 서비스에 회원가입
    @Operation(summary = "카카오로그인", description = "간편가입 & 로그인")
    @GetMapping("/callback/kakao")
    public ResponseEntity<KakaoLoginResponse> handleDirectCallback(
            @Parameter(description = "카카오 인가 code") @RequestParam("code") String code) throws IOException  {
        log.info("/callback/kakao 접속");

        // 인가 코드로 액세스 토큰 발급
        String accessToken = kakaoService.getAccessTokenFromKakao(code);
        log.info("엑세스 토큰 발급");

        // 액세스 토큰으로 사용자 정보 조회
        KakaoUserInfoResponseDto userInfo = kakaoService.getUserInfo(accessToken);
        log.info("엑세스 토큰으로 사용자 정보 조회 성공");

        // 사용자 정보 DB에 저장 or 로그인 처리
        User user = userService.saveOrLogin(userInfo);
        log.info("사용자 정보 DB 저장");

        // user_id 암호화
        String publicId = idObfuscator.encode(user.getUserId());
        return ResponseEntity.ok(new KakaoLoginResponse(publicId));
    }

    @Operation(summary = "백엔드 카카오로그인 테스트", description = "code 받는 컨트롤러")
    @GetMapping("/callback")
    public void test(@RequestParam("code") String code) {
        log.info("code={}", code);
    }

}