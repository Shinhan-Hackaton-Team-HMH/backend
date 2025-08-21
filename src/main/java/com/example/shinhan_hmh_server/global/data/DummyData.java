package com.example.shinhan_hmh_server.global.data;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
public class DummyData {
    private final UserRepository userRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void init(){
        User user = User.builder()
                .kakaoId(1111L)
                .profileNickname("홍길동")
                .build();

        userRepository.save(user);

        User user2 = User.builder()
                .kakaoId(2222L)
                .profileNickname("지니")
                .build();

        userRepository.save(user2);
    }
}
