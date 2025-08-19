package com.example.shinhan_hmh_server.profile.domain;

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
}

