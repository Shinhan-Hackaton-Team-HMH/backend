package com.example.shinhan_hmh_server.temporary.repository;

import com.example.shinhan_hmh_server.temporary.domain.CampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampaignRepository extends JpaRepository<CampaignEntity, Long> {
    Optional<CampaignEntity> findByBusiness_User_UserId(Long userId);
}
