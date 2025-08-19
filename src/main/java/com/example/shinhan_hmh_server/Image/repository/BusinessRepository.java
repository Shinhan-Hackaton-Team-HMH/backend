package com.example.shinhan_hmh_server.Image.repository;

import com.example.shinhan_hmh_server.Image.domain.BusinessEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessRepository extends JpaRepository<BusinessEntity, Long> {

}
