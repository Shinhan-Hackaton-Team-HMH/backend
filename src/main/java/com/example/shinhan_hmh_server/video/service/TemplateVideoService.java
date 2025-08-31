package com.example.shinhan_hmh_server.video.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.video.domain.TemplateVideoEntity;
import com.example.shinhan_hmh_server.video.dto.VideoCompleteResponseDto;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
import com.example.shinhan_hmh_server.video.repository.TemplateVideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TemplateVideoService {

    private final UserRepository userRepository;
    private final TemplateVideoRepository templateVideoRepository;

    public VideoCompleteResponseDto checkVideoCompleted(Long businessId, Long templateId, Long userId) {
        Optional<TemplateVideoEntity> optional = templateVideoRepository
                .findByIdAndBusiness_BizIdAndUser_UserId(templateId, businessId, userId);

        boolean completed = optional.map(video ->
                video.getUrl() != null && !video.getUrl().isBlank()
        ).orElse(false);

        return new VideoCompleteResponseDto(completed);
    }

    public VideoResponseDto getVideoUrl(Long templateId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));

        TemplateVideoEntity entity = templateVideoRepository.findByIdAndUser(templateId, user)
                .orElseThrow(() -> new IllegalArgumentException("영상 정보를 찾을 수 없습니다."));

        return new VideoResponseDto(entity.getUrl());
    }
}
