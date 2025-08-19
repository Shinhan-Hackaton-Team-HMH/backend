package com.example.shinhan_hmh_server.Image.repository;

import com.example.shinhan_hmh_server.Image.domain.BusinessEntity;
import com.example.shinhan_hmh_server.profile.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusinessRepository extends JpaRepository<BusinessEntity, Long> {
    Optional<BusinessEntity> findByUser(User user);
    Optional<BusinessEntity> findByBizIdAndUserUserId(Long bizId, Long userId);
}
