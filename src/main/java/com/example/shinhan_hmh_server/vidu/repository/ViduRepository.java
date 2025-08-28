package com.example.shinhan_hmh_server.vidu.repository;

import com.example.shinhan_hmh_server.vidu.domain.ViduEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ViduRepository extends JpaRepository<ViduEntity, Long> {
    List<ViduEntity> findByTaskId(String taskId);
}
