package com.example.shinhan_hmh_server.Image.domain;


import com.example.shinhan_hmh_server.profile.domain.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "business")
public class BusinessEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;        // 테이블 Id

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(length = 1024)
    private String biz_url; // 사업자 등록증 url

    private String biz_number; //사업자 등록번호

    private String biz_name; // 사업자명

    private String owner_name; // 대표자명

    private String address; // 사업장 주소

    private String biz_type; // 업종 대분류

    private String biz_subtype; // 업종 소분류


}
