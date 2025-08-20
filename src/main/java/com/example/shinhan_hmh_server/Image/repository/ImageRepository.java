package com.example.shinhan_hmh_server.Image.repository;

import com.example.shinhan_hmh_server.Image.domain.TemplateImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<TemplateImageEntity, Long> {
}
