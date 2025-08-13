package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.dto.KakaoTokenResponseDto;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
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

    private final WebClient kauthClient;
    private final WebClient kapiClient;

    public KakaoService(
            @Value("${kakao.client_id}") String clientId,
            @Value("${kakao.redirect_uri}") String redirectUri
    ) {
        this.clientId = clientId;
        this.redirectUri = redirectUri;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .responseTimeout(Duration.ofSeconds(60))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(60))
                        .addHandlerLast(new WriteTimeoutHandler(60)));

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
        KakaoTokenResponseDto token = kauthClient.post()
                .uri("/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "authorization_code")
                                .with("client_id", clientId)
                                .with("redirect_uri", redirectUri)
                                .with("code", code)
                )
                .retrieve()
                .onStatus(HttpStatusCode::isError, res ->
                        res.bodyToMono(String.class).flatMap(body -> {
                            log.error("[TOKEN ERR] status={}, body={}", res.statusCode(), body);
                            return Mono.error(new RuntimeException("Kakao Token Error: " + body));
                        })
                )
                .bodyToMono(KakaoTokenResponseDto.class)
                .timeout(Duration.ofSeconds(60))
                .block();

        if (token == null || token.getAccessToken() == null) {
            throw new RuntimeException("토큰 파싱 실패: " + token);
        }

        log.info("[TOKEN OK] access_token={}", token.getAccessToken());
        log.info("[TOKEN INFO] refresh_token={}, id_token={}, scope={}, expires_in={}",
                token.getRefreshToken(), token.getIdToken(), token.getScope(), token.getExpiresIn());

        return token.getAccessToken();
    }

    public KakaoUserInfoResponseDto getUserInfo(String accessToken) {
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
                .timeout(Duration.ofSeconds(60))
                .block();

        if (userInfo == null) throw new RuntimeException("사용자 정보 응답이 null");

        Long id = userInfo.getUserId();
        String nickname = (userInfo.getProperties() != null)
                ? userInfo.getProperties().getNickname()
                : null;
        String profile = (userInfo.getProperties() != null)
                ? userInfo.getProperties().getProfileImage()
                : null;

        log.info("[USER OK] id={}, nickname={}, profileImage={}", id, nickname, profile);
        return userInfo;
    }
}