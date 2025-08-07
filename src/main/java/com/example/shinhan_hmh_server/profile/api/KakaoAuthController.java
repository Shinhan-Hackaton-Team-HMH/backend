package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.service.KakaoService;
import com.example.shinhan_hmh_server.profile.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.result.view.RedirectView;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class KakaoAuthController {

    private final UserService userService;
    private final KakaoService kakaoService;

    @GetMapping("/callback/kakao")
    public ResponseEntity<String> kakaoCallback(@RequestParam String code) {
        //System.out.println("카카오에서 받은 code = " + code);
        return ResponseEntity.ok("카카오에서 받은 code = " + code);
    }

    // 소셜 로그인을 마치면 자동으로 실행되는 API
    // 인가 코드를 이용해 토큰을 받고, 해당 토큰으로 사용자 정보를 이용하여 서비스에 회원가입
    @GetMapping("/callback")
    public RedirectView callback(@RequestParam("code") String code) throws IOException {
        System.out.println("👉 인가 코드: " + code);

        // 1. 인가 코드로 액세스 토큰 발급
        String accessToken = kakaoService.getAccessTokenFromKakao(code);
        System.out.println("👉 액세스 토큰: " + accessToken);

        // 2. 액세스 토큰으로 사용자 정보 조회
        KakaoUserInfoResponseDto userInfo = kakaoService.getUserInfo(accessToken);
        System.out.println("👉 사용자 정보: " + userInfo);

        // 3. 사용자 정보 DB에 저장 or 로그인 처리
        User user = userService.saveOrLogin(userInfo);
        System.out.println("👉 로그인/가입된 사용자 ID: " + user.getUserId());

        // 4. 프론트엔드로 리다이렉트
        String redirectUrl = "http://localhost:3000/login/success?userId=" + user.getUserId();
        return new RedirectView(redirectUrl);
    }

}
