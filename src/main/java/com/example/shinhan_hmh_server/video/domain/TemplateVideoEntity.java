package com.example.shinhan_hmh_server.video.domain;

import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.profile.domain.User;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "template_video")
public class TemplateVideoEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(length = 1024)
    private String url; // 광고 영상 Url

    @Column(columnDefinition = "bigint default 0")
    private Long cnt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biz_id")
    private BusinessEntity business;
}
