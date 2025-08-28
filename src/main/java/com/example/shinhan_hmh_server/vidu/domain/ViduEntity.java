package com.example.shinhan_hmh_server.vidu.domain;

import com.example.shinhan_hmh_server.profile.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "vidu")
public class ViduEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "image_template", nullable = false)
    private Long imageTemplate;

    @Column(name = "text1")
    private String text1;

    @Column(name = "text2")
    private String text2;

    @Column(name = "text3")
    private String text3;

    @Column(length = 1024)
    private String imgUrl;

    private String template;

    @Column(length = 1024)
    private String videoUrl;

    @Column(name = "task_id")
    private String taskId;
}
