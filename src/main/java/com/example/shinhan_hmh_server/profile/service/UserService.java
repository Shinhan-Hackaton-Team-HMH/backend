package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Transactional(timeout = 7)
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User saveOrLogin(KakaoUserInfoResponseDto userInfo) {
        log.info("[saveOrLogin] 시작 - userInfo: {}", userInfo);

        String kakaoId = String.valueOf(userInfo.getUserId());
        String nickname = (userInfo.getProperties()!=null && userInfo.getProperties().getNickname()!=null)
                ? userInfo.getProperties().getNickname() : "카카오유저";
        String profileImage = (userInfo.getProperties()!=null) ? userInfo.getProperties().getProfileImage() : null;

        log.info("[saveOrLogin] 추출된 정보 - kakaoId: {}, nickname: {}, profileImage: {}", kakaoId, nickname, profileImage);

        try {
            log.info("[saveOrLogin] findByUserId 호출");
            var opt = userRepository.findByUserId(kakaoId);
            log.info("[saveOrLogin] findByUserId 반환 - isPresent={}", opt.isPresent());

            if (opt.isPresent()) {
                log.info("[saveOrLogin] 기존 사용자 발견 - {}", opt.get().getUserId());
                return opt.get();
            }

            log.info("[saveOrLogin] 신규 사용자, 저장 시도");
            var saved = userRepository.save(User.builder()
                    .userId(kakaoId)
                    .profileNickname(nickname)
                    .profileImage(profileImage)
                    .build());
            log.info("[saveOrLogin] 저장 완료 - {}", saved.getUserId());
            return saved;
        } catch (Exception e) {
            log.error("[saveOrLogin] DB 단계에서 예외 발생", e);
            throw e;
        }
    }

    // 저장 직전 로그까지 뜸
//    public User saveOrLogin(KakaoUserInfoResponseDto userInfo) {
//        log.info("[saveOrLogin] 시작 - userInfo: {}", userInfo);
//
//        String kakaoId = String.valueOf(userInfo.getUserId());
//        String nickname = (userInfo.getProperties() != null && userInfo.getProperties().getNickname() != null)
//                ? userInfo.getProperties().getNickname()
//                : "카카오유저";
//        String profileImage = (userInfo.getProperties() != null)
//                ? userInfo.getProperties().getProfileImage()
//                : null;
//
//        log.info("[saveOrLogin] 추출된 정보 - kakaoId: {}, nickname: {}, profileImage: {}",
//                kakaoId, nickname, profileImage);
//
//        // DB 조회
//        log.info("[saveOrLogin] findByUserId 호출");
//        return userRepository.findByUserId(kakaoId)
//                .map(user -> {
//                    log.info("[saveOrLogin] 기존 사용자 발견 - {}", user.getUserId());
//                    return user;
//                })
//                .orElseGet(() -> {
//                    log.info("[saveOrLogin] 신규 사용자, 저장 시도");
//                    User newUser = User.builder()
//                            .userId(kakaoId)
//                            .profileNickname(nickname)
//                            .profileImage(profileImage)
//                            .build();
//                    User savedUser = userRepository.save(newUser);
//                    log.info("[saveOrLogin] 저장 완료 - {}", savedUser.getUserId());
//                    return savedUser;
//                });
//    }


//    public User saveOrLogin(KakaoUserInfoResponseDto userInfo) {
//
//        String kakaoId = String.valueOf(userInfo.getUserId());
//        String nickname = (userInfo.getProperties() != null && userInfo.getProperties().getNickname() != null)
//                ? userInfo.getProperties().getNickname()
//                : "카카오유저";
//        String profileImage = (userInfo.getProperties() != null)
//                ? userInfo.getProperties().getProfileImage()
//                : null;
//
//        return userRepository.findByUserId(kakaoId)
//                .orElseGet(() -> userRepository.save(
//                        User.builder()
//                                .userId(kakaoId)
//                                .profileNickname(nickname)
//                                .profileImage(profileImage)
//                                .build()
//                ));
//    }

}
