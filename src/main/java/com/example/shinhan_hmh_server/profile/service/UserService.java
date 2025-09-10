package com.example.shinhan_hmh_server.profile.service;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.ocr.repository.BusinessRepository;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.dto.KakaoLoginResponse;
import com.example.shinhan_hmh_server.profile.dto.KakaoUserInfoResponseDto;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.temporary.domain.CampaignEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.shinhan_hmh_server.common.AdvertisingProgressStep.NOT_STARTED;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository; // ★추가
    private final IdObfuscator idObfuscator;

    @Transactional
    public KakaoLoginResponse saveOrLogin(KakaoUserInfoResponseDto userInfo) {
        log.info("[saveOrLogin 접속] - userInfo: {}", userInfo);

        Long kakaoId = userInfo.getUserId();
        String nickname = (userInfo.getProperties() != null)
                ? userInfo.getProperties().getNickname()
                : null;

        log.info("[saveOrLogin] 추출된 정보 - kakaoId: {}, nickname: {}", kakaoId, nickname);

        User user = userRepository.findByKakaoId(kakaoId)
                .map(u -> {
                    if (!nickname.equals(u.getProfileNickname())) {
                        u.setProfileNickname(nickname);
                        log.info("[saveOrLogin] 기존 사용자 업데이트 - {}", u.getUserId());
                    } else {
                        log.info("[saveOrLogin] 기존 사용자 - 변경 없음 - {}", u.getUserId());
                    }
                    return u;
                })
                .orElseGet(() -> {
                    User saved = userRepository.save(
                            User.builder()
                                    .kakaoId(kakaoId)
                                    .profileNickname(nickname)
                                    .progressStep(NOT_STARTED)
                                    .build()
                    );
                    log.info("[saveOrLogin] 신규 사용자 저장 - {}", saved.getUserId());
                    return saved;
                });

        String publicId = idObfuscator.encode(user.getUserId());

        BusinessEntity business = businessRepository.findByUser(user).orElse(null);

        Long bizId = (business != null) ? business.getBizId() : null;

        Long campaignId = null;
        if (business != null && business.getCampaigns() != null && !business.getCampaigns().isEmpty()) {
            campaignId = business.getCampaigns()
                    .stream()
                    .max((c1, c2) -> c1.getStartDate().compareTo(c2.getStartDate()))
                    .map(CampaignEntity::getId)
                    .orElse(null);
        }

        return new KakaoLoginResponse(publicId, user.getProgressStep(), bizId, campaignId);
    }
}
