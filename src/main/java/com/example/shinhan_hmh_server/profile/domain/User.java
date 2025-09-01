package com.example.shinhan_hmh_server.profile.domain;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId; // 테이블 기본 id

    @Column(name = "kakao_id")
    private Long kakaoId; // 카카오 id

    @Column(name = "profile_nickname")
    private String profileNickname; // kakao 닉네임

    @Column(name = "progress_step")
    @Enumerated(EnumType.STRING)
    private AdvertisingProgressStep progressStep; // 임시저장 ENUM 값

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private BusinessEntity business;
}

