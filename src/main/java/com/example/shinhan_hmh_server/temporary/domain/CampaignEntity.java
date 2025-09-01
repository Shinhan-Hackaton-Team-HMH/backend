package com.example.shinhan_hmh_server.temporary.domain;

import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Getter
@Setter
@Entity
@Table(name = "campaign")
public class CampaignEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_id")
    private Long id;

    private String cityProvince; // 시/도

    private String cityCountryDistrict; // 시/군/구

    private LocalDate startDate;   // 시작일

    private LocalDate endDate;     // 종료일

    private int budget;    // 예산

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biz_id", nullable = false)
    private BusinessEntity business;

}
