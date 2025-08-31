package com.example.shinhan_hmh_server.video.repository;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.video.domain.TemplateVideoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TemplateVideoRepository extends JpaRepository<TemplateVideoEntity, Long> {
    Optional<TemplateVideoEntity> findByIdAndBusiness_BizIdAndUser_UserId(Long id, Long bizId, Long userId);
    Optional<TemplateVideoEntity> findByIdAndUser(Long id, User user);
}
