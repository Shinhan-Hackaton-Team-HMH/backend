package com.example.shinhan_hmh_server.temporary.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "campaign_budget")
public class CampaignBudgetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_budget_id")
    private Long id;

    private String deviceType;      // 기기종류

    private String deviceCount;     // 기기대수

    @ElementCollection
    @CollectionTable(
            name = "campaign_budget_exposure_time_slots",
            joinColumns = @JoinColumn(name = "campaign_budget_id")
    )
    private List<String> exposureTimeSlots = new ArrayList<>();     // 광고 노출 시간대

    private String exposureCount;   // 광고 송출 횟수

    private String campaignBudget;  // 광고 집행 예산

    private boolean premium;        // 프리미엄 영상 여부

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private CampaignEntity campaign;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "biz_id", nullable = false)
//    private BusinessEntity business;
}
