package com.example.shinhan_hmh_server.temporary.domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "naver_place")
public class NaverPlaceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "naver_place_id")
    private Long id;

    @Column(length = 1024)
    private String naverPlaceUrl;   // 네이버 플레이스 url

    private String keyword;   // 가게 키워드

    private String description; // 가게 정보

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private CampaignEntity campaign;
}
