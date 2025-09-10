package com.example.shinhan_hmh_server.ocr.domain;


import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.temporary.domain.CampaignEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "business")
public class BusinessEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "biz_id")
    private Long bizId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(length = 1024)
    private String biz_url; // 사업자 등록증 url

    private String biz_number; //사업자 등록번호

    private String biz_name; // 사업자명

    private String owner_name; // 대표자명

    private String address; // 사업장 주소

    private String biz_type; // 업종 대분류

    private String biz_subtype; // 업종 소분류

    @OneToMany(mappedBy = "business", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CampaignEntity> campaigns = new ArrayList<>();

    public void updateFrom(BusinessUpdateRequestDto req) {
        this.biz_number = req.getBiz_number();
        this.biz_name = req.getBiz_name();
        this.owner_name = req.getOwner_name();
        this.address = req.getAddress();
        this.biz_type = req.getBiz_type();
        this.biz_subtype = req.getBiz_subtype();
    }
}
