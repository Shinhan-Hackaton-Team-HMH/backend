package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.dto.KakaoTokenResponseDto;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class KakaoService {

    private final String clientId;
    private final String redirectUri;
    private final WebClient webClient;

    private static final String KAUTH_TOKEN_URL = "https://kauth.kakao.com";
    private static final String KAPI_USER_URL = "https://kapi.kakao.com";

    public KakaoService(
            @Value("${kakao.client_id}") String clientId,
            @Value("${kakao.redirect_uri}") String redirectUri
    ) {
        this.clientId = clientId;
        this.redirectUri = redirectUri;
        this.webClient = WebClient.create();
    }

    public String getAccessTokenFromKakao(String code) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("client_id", clientId);
        formData.add("redirect_uri", redirectUri);
        formData.add("code", code);

        try {
            String kakaoResponse = webClient.post()
                    .uri(KAUTH_TOKEN_URL + "/oauth/token")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, res ->
                            res.bodyToMono(String.class).flatMap(body -> {
                                log.error("400 에러 - 잘못된 요청: {}", body);
                                return Mono.error(new RuntimeException("Kakao 400 에러: " + body));
                            })
                    )
                    .onStatus(HttpStatusCode::is5xxServerError, res ->
                            res.bodyToMono(String.class).flatMap(body -> {
                                log.error("500 에러 - 서버 오류: {}", body);
                                return Mono.error(new RuntimeException("Kakao 서버 에러: " + body));
                            })
                    )
                    .bodyToMono(String.class)
                    .block();

            ObjectMapper om = new ObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            JsonNode root = om.readTree(kakaoResponse);
            String accessToken = root.path("access_token").asText(null);
            if (accessToken == null) {
                log.error("[PARSE] access_token 없음: {}", kakaoResponse);
                throw new RuntimeException("토큰 파싱 실패");
            }
            log.info("[카카오] access_token: {}", accessToken);
            return accessToken;

        } catch (Exception e) {
            log.error("access_token 발급 중 예외 발생: {}", e.getMessage(), e);
            throw new RuntimeException("카카오 access_token 발급 실패", e);
        }
    }

    // 수정된 부분: GET 요청에 Content-Type 헤더를 제거했습니다.
    public KakaoUserInfoResponseDto getUserInfo(String accessToken) {
        KakaoUserInfoResponseDto userInfo = WebClient.create(KAPI_USER_URL)
                .get()
                .uri("/v2/user/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        res -> Mono.error(new RuntimeException("잘못된 요청입니다")))
                .onStatus(HttpStatusCode::is5xxServerError,
                        res -> Mono.error(new RuntimeException("카카오 서버 오류입니다")))
                .bodyToMono(KakaoUserInfoResponseDto.class)
                .block();

        log.info("[KakaoService] Auth ID ---> {}", userInfo.getUserId());

        return userInfo;
    }
}