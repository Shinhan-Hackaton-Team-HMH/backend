package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.dto.TestResponse;
import com.example.shinhan_hmh_server.profile.service.KakaoService;
import com.example.shinhan_hmh_server.profile.service.UserService;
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
public class KakaoAuthController {

    private final UserService userService;
    private final KakaoService kakaoService;

    @GetMapping
    public TestResponse test() {
        log.info("프론트엔드 테스트 api 접속");
        return new TestResponse("호출성공");
    }

//    @GetMapping("/callback/kakao")
//    public ResponseEntity<?> handleDirectCallback(@RequestParam("code") String code) throws IOException {
//        log.info("카카오 서버로부터 GET 요청으로 인가 코드 수신");
//        String accessToken = kakaoService.getAccessTokenFromKakao(code);
//        KakaoUserInfoResponseDto userInfo = kakaoService.getUserInfo(accessToken);
//        User user = userService.saveOrLogin(userInfo);
//        return ResponseEntity.ok("로그인 성공 = " + user.getUserId());
//    }

    // 인가 코드를 이용해 토큰을 받고, 해당 토큰으로 사용자 정보를 이용하여 서비스에 회원가입
    @GetMapping("/callback/kakao")
    public ResponseEntity<?> handleDirectCallback(@RequestParam("code") String code) throws IOException  {
        log.info("/callback/kakao 접속");

        // 1. 인가 코드로 액세스 토큰 발급
        String accessToken = kakaoService.getAccessTokenFromKakao(code);
        log.info("엑세스 토큰 발급");

        // 2. 액세스 토큰으로 사용자 정보 조회
        KakaoUserInfoResponseDto userInfo = kakaoService.getUserInfo(accessToken);
        log.info("엑세스 토큰으로 사용자 정보 조회 성공");

        // 3. 사용자 정보 DB에 저장 or 로그인 처리
        User user = userService.saveOrLogin(userInfo);
        log.info("사용자 정보 DB 저장");

        return ResponseEntity.ok("로그인 성공 = " + user.getUserId());
    }

}