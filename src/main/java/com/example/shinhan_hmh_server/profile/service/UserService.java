package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User saveOrLogin(KakaoUserInfoResponseDto userInfo) {
        log.info("[saveOrLogin 접속] - userInfo: {}", userInfo);

        String kakaoId = String.valueOf(userInfo.getUserId());


        var props = userInfo.getProperties();
        String nickname = (props != null && props.getNickname() != null && !props.getNickname().isBlank())
                ? props.getNickname()
                : "카카오유저";
        String profileImage = (props != null && props.getProfileImage() != null && !props.getProfileImage().isBlank())
                ? props.getProfileImage()
                : null;

        log.info("[saveOrLogin] 추출된 정보 - kakaoId: {}, nickname: {}, profileImage: {}", kakaoId, nickname, profileImage);

        // DB 조회
        return userRepository.findByUserId(kakaoId)
                .map(user -> {
                    log.info("[saveOrLogin] 기존 사용자 발견 - {}", user.getUserId());
                    return user;
                })
                .orElseGet(() -> {
                    log.info("[saveOrLogin] 신규 사용자, 저장 시도");
                    User saved = userRepository.save(
                            User.builder()
                                    .userId(kakaoId)
                                    .profileNickname(nickname)
                                    .profileImage(profileImage)
                                    .build()
                    );
                    log.info("[saveOrLogin] 저장 완료 - {}", saved.getUserId());
                    return saved;
                });
    }
}