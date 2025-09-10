package com.example.shinhan_hmh_server.temporary.repository;

import com.example.shinhan_hmh_server.temporary.domain.NaverPlaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NaverPlaceRepository extends JpaRepository<NaverPlaceEntity, Long> {
    Optional<NaverPlaceEntity> findByCampaignId(Long campaignId);
}
