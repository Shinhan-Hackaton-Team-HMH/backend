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

//    public User saveOrLogin(KakaoUserInfoResponseDto kakaoDto) {
//
//        String userId = String.valueOf(kakaoDto.getUserId());
//        String nickname = kakaoDto.getProperties().getNickname();
//        String profileImage = kakaoDto.getProperties().getProfileImage();
//
//        if (kakaoDto.getProperties() == null) {
//            System.out.println("❗ properties is null");
//            throw new RuntimeException("kakaoDto.getProperties() is null");
//        }
//
//        System.out.println("👉 nickname: " + nickname);
//        System.out.println("👉 profileImage: " + profileImage);
//
//        return userRepository.findByUserId(userId)
//                .orElseGet(() -> {
//                    User newUser = new User();
//                    newUser.setUserId(userId);
//                    newUser.setProfile_nickname(nickname);
//                    newUser.setProfileImage(profileImage);
//                    System.out.println("✅ 새 사용자 저장 시도");
//                    return userRepository.save(newUser);
//                });
//    }

    public User saveOrLogin(KakaoUserInfoResponseDto kakaoDto) {
        String userId = String.valueOf(kakaoDto.getUserId());
        String nickname = kakaoDto.getProperties() != null && kakaoDto.getProperties().getNickname() != null
                ? kakaoDto.getProperties().getNickname()
                : "카카오유저";
        String profileImage = kakaoDto.getProperties() != null && kakaoDto.getProperties().getProfileImage() != null
                ? kakaoDto.getProperties().getProfileImage()
                : "https://default-image.com/default.png"; // 기본 이미지 URL

        return userRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUserId(userId);
                    newUser.setProfile_nickname(nickname);
                    newUser.setProfileImage(profileImage);
                    return userRepository.save(newUser);
                });
    }

}
