package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.repository.BusinessRepository;
import com.example.shinhan_hmh_server.profile.dto.KakaoLoginResponse;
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

    private final UserService userService;
    private final IdObfuscator idObfuscator;
    private final BusinessRepository businessRepository;

    private final WebClient kauthClient;
    private final WebClient kapiClient;

    private final String clientId;
    private final String redirectUri;


    public KakaoService(
            UserService userService,
            IdObfuscator idObfuscator,
            BusinessRepository businessRepository,
            WebClient.Builder webClientBuilder,
            @Value("${kakao.client_id}") String clientId,
            @Value("${kakao.redirect_uri}") String redirectUri
    ) {
        this.userService = userService;
        this.idObfuscator = idObfuscator;
        this.clientId = clientId;
        this.redirectUri = redirectUri;
        this.businessRepository = businessRepository;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .responseTimeout(Duration.ofSeconds(60))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(60))
                        .addHandlerLast(new WriteTimeoutHandler(60)));

        ReactorClientHttpConnector connector = new ReactorClientHttpConnector(httpClient);

        this.kauthClient = webClientBuilder
                .clientConnector(connector)
                .baseUrl("https://kauth.kakao.com")
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();

        this.kapiClient = webClientBuilder
                .clientConnector(connector)
                .baseUrl("https://kapi.kakao.com")
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public KakaoLoginResponse loginWithKakao(String code) {
        String accessToken = getAccessTokenFromKakao(code);
        KakaoUserInfoResponseDto userInfo = getUserInfo(accessToken);
        return userService.saveOrLogin(userInfo);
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

        log.info("[USER OK] id={}, nickname={}", id, nickname);
        return userInfo;
    }
}