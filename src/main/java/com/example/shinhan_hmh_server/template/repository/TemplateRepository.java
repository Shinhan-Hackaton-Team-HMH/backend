package com.example.shinhan_hmh_server.template.repository;

import com.example.shinhan_hmh_server.template.domain.TemplateImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TemplateRepository extends JpaRepository<TemplateImageEntity, Long> {
    List<TemplateImageEntity> findByTaskId(String taskId);
    Optional<TemplateImageEntity> findByUserUserIdAndImgUrl(Long userId, String imageUrl);
    Optional<TemplateImageEntity> findByUserUserIdAndVideoTemplateAndImageTemplate(Long userId, Long videoTemplate, Long imageTemplate);

}
