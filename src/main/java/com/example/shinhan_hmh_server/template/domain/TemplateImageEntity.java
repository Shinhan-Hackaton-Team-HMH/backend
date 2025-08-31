package com.example.shinhan_hmh_server.template.domain;

import com.example.shinhan_hmh_server.profile.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "template_images")
public class TemplateImageEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "video_template", nullable = false)
    private Long videoTemplate; // 영상 템플릿 번호

    @Column(name = "image_template", nullable = false)
    private Long imageTemplate; // 템플릿에서의 이미지 순서

    @Column(name = "text1")
    private String text1;

    @Column(name = "text2")
    private String text2;

    @Column(name = "text3")
    private String text3;

    @Column(name = "task_id")
    private String taskId;

    @Column(length = 1024)
    private String imgUrl;  // 이미지 url

    @Column(name = "vidu_url", length = 1024)
    private String viduUrl; // vidu url

//    @Column(name = "video_url", length = 1024)
//    private String videoUrl;
}
