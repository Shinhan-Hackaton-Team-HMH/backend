package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Slf4j
@Service
public class KakaoService {

    private final String clientId;
    private final String redirectUri;
    private final WebClient kauthClient; // 토큰
    private final WebClient kapiClient;  // 유저정보

    public KakaoService(
            @Value("${kakao.client_id}") String clientId,
            @Value("${kakao.redirect_uri}") String redirectUri
    ) {
        this.clientId = clientId;
        this.redirectUri = redirectUri;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .responseTimeout(Duration.ofSeconds(10))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(10))
                        .addHandlerLast(new WriteTimeoutHandler(10)));

        ReactorClientHttpConnector connector = new ReactorClientHttpConnector(httpClient);

        this.kauthClient = WebClient.builder()
                .baseUrl("https://kauth.kakao.com")
                .clientConnector(connector)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.kapiClient = WebClient.builder()
                .baseUrl("https://kapi.kakao.com")
                .clientConnector(connector)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String getAccessTokenFromKakao(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", clientId);
        form.add("redirect_uri", redirectUri);
        form.add("code", code);

        log.info("[TOKEN REQ] redirect_uri={}, code={}", redirectUri, code);

        String kakaoResponse;
        try {
            kakaoResponse = kauthClient.post()
                    .uri("/oauth/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(form))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).flatMap(body -> {
                                log.error("[TOKEN ERR] status={}, body={}", res.statusCode(), body);
                                return Mono.error(new RuntimeException("Kakao Token Error: " + body));
                            })
                    )
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(12))
                    .doOnError(e -> log.error("[TOKEN EXC] {}", e.toString(), e))
                    .block(Duration.ofSeconds(15));
        } catch (Exception e) {
            log.error("[TOKEN CALL FAILED] {}", e.toString(), e);
            throw new RuntimeException("카카오 토큰 요청 실패", e);
        }

        try {
            ObjectMapper om = new ObjectMapper()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            JsonNode root = om.readTree(kakaoResponse);
            String accessToken = root.path("access_token").asText(null);
            if (accessToken == null) {
                log.error("[PARSE] access_token 없음: {}", kakaoResponse);
                throw new RuntimeException("토큰 파싱 실패");
            }
            log.info("[TOKEN OK] access_token={}", accessToken);
            return accessToken;
        } catch (Exception e) {
            log.error("[TOKEN PARSE ERR] {}", e.getMessage(), e);
            throw new RuntimeException("카카오 access_token 발급/파싱 실패", e);
        }
    }

    public KakaoUserInfoResponseDto getUserInfo(String accessToken) {
        log.info("getUserInfo 진입 = {}", accessToken);

        try {
            KakaoUserInfoResponseDto userInfo = kapiClient.get()
                    .uri("/v2/user/me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).flatMap(body -> {
                                log.error("[USER ERR] status={}, body={}", res.statusCode(), body);
                                return Mono.error(new RuntimeException("Kakao UserInfo Error: " + body));
                            })
                    )
                    .bodyToMono(KakaoUserInfoResponseDto.class)
                    .timeout(Duration.ofSeconds(15)) // 전체 작업에 대한 타임아웃
                    .block();

            log.info("[USER OK] id={}", userInfo.getUserId());
            return userInfo;

        } catch (Exception e) {
            log.error("[USER CALL FAILED] {}", e.toString(), e);
            throw new RuntimeException("카카오 사용자 정보 요청 실패", e);
        }
    }
}
