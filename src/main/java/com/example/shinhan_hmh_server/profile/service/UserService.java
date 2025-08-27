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

        Long kakaoId = userInfo.getUserId();

        String nickname = (userInfo.getProperties() != null)
                ? userInfo.getProperties().getNickname()
                : null;

        log.info("[saveOrLogin] 추출된 정보 - kakaoId: {}, nickname: {}", kakaoId, nickname);
        log.info("[saveOrLogin] 추출된 정보 - return 들어감");

        // DB 조회
        return userRepository.findByKakaoId(kakaoId)
                .map(u -> {
                    if (!nickname.equals(u.getProfileNickname())) {
                        u.setProfileNickname(nickname);
                        log.info("[saveOrLogin] 기존 사용자 업데이트 - {}", u.getUserId());
                    } else {
                        log.info("[saveOrLogin] 기존 사용자 - 변경 없음 - {}", u.getUserId());
                    }
                    return u;
                })
                .orElseGet(() -> {
                    User saved = userRepository.save(
                            User.builder()
                                    .kakaoId(kakaoId)
                                    .profileNickname(nickname)
                                    .build()
                    );
                    log.info("[saveOrLogin] 신규 사용자 저장 - {}", saved.getUserId());
                    return saved;
                });
    }
}