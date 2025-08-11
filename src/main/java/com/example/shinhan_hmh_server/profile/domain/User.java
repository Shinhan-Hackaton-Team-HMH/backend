package com.example.shinhan_hmh_server.profile.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
    @Column(name = "user_id")            // ✅ 명시
    private String userId;

    @Column(name = "profile_nickname")   // 이미 명시됨
    private String profileNickname;

    @Column(name = "profile_image")      // ✅ 명시 권장
    private String profileImage;

}