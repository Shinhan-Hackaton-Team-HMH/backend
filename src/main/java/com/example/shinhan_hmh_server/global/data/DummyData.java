package com.example.shinhan_hmh_server.global.data;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.example.shinhan_hmh_server.common.AdvertisingProgressStep.NOT_STARTED;

@Slf4j
@Component
@Profile("local")
@Transactional
@RequiredArgsConstructor
public class DummyData {

    private final UserRepository userRepository;
    private final IdObfuscator idObfuscator;

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        User user = User.builder()
                .kakaoId(1111L)
                .profileNickname("홍길동")
                .progressStep(NOT_STARTED)
                .build();

        userRepository.save(user);

        User user2 = User.builder()
                .kakaoId(2222L)
                .profileNickname("지니")
                .progressStep(NOT_STARTED)
                .build();

        userRepository.save(user2);

        String publicId = idObfuscator.encode(user.getUserId());
        log.info("[DUMMY] 유저 생성됨 - publicId='{}'", publicId);

    }

}
