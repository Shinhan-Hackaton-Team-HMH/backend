package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User saveOrLogin(KakaoUserInfoResponseDto userInfo) {
        String kakaoId = String.valueOf(userInfo.getUserId());
        String nickname = userInfo.getProperties().getNickname();
        String profileImage = userInfo.getProperties().getProfileImage();

        return userRepository.findByUserId(kakaoId)
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .userId(kakaoId)
                                .profile_nickname(nickname)
                                .profileImage(profileImage)
                                .build()
                ));
    }

}
