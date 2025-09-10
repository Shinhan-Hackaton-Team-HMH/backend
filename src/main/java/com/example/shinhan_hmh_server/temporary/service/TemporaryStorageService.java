package com.example.shinhan_hmh_server.temporary.service;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.ocr.repository.BusinessRepository;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.temporary.domain.CampaignBudgetEntity;
import com.example.shinhan_hmh_server.temporary.domain.CampaignEntity;
import com.example.shinhan_hmh_server.temporary.domain.NaverPlaceEntity;
import com.example.shinhan_hmh_server.temporary.dto.*;
import com.example.shinhan_hmh_server.temporary.repository.CampaignBudgetRepository;
import com.example.shinhan_hmh_server.temporary.repository.CampaignRepository;
import com.example.shinhan_hmh_server.temporary.repository.NaverPlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TemporaryStorageService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final CampaignRepository campaignRepository;
    private final NaverPlaceRepository naverPlaceRepository;
    private final CampaignBudgetRepository campaignBudgetRepository;
    private final IdObfuscator idObfuscator;

    // 1단계 사업자 등록증 단계까지 완료한 사람
    public BusinessUpdateRequestDto getBusinessInfo(String encryptedUserId) {
        Long userId = idObfuscator.decode(encryptedUserId);

        BusinessEntity e = businessRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 사용자의 사업자 정보가 존재하지 않습니다."));

        return new BusinessUpdateRequestDto() {{
            setBiz_number(e.getBiz_number());
            setBiz_name(e.getBiz_name());
            setOwner_name(e.getOwner_name());
            setAddress(e.getAddress());
            setBiz_type(e.getBiz_type());
            setBiz_subtype(e.getBiz_subtype());
        }};
    }

    // 2단계 광고 청약 데이터 받기
    public void createCampaign(Long businessId, CampaignRequestDto req) {
        BusinessEntity biz = businessRepository.findById(businessId)
                .orElseThrow(() -> new IllegalArgumentException("사업자 정보를 찾을 수 없습니다. bizId=" + businessId));

        CampaignEntity c = new CampaignEntity();
        c.setBusiness(biz);
        c.setCityProvince(req.getCityProvince());
        c.setCityCountryDistrict(req.getCityCountryDistrict());
        c.setStartDate(req.getStartDate());
        c.setEndDate(req.getEndDate());
        c.setBudget(req.getBudget());

        campaignRepository.save(c);

        User user = biz.getUser();
        user.setProgressStep(AdvertisingProgressStep.CAMPAIGN_SETUP);
    }

    // 2단계 광고 청약까지 완료한 사람
    public CampaignResponseDto getCampaignSetupData(String encryptedUserId) {
        Long userId = idObfuscator.decode(encryptedUserId);

        CampaignEntity e = campaignRepository.findByBusiness_User_UserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 사용자의 사업자 정보가 존재하지 않습니다."));

        return CampaignResponseDto.builder()
                .campaignId(e.getId())
                .cityProvince(e.getCityProvince())
                .cityCountryDistrict(e.getCityCountryDistrict())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .budget(e.getBudget())
                .build();
    }

    // 3단계 광고 예산 데이터 받기
    public void createCampaignBudget(Long campaignId, List<CampaignBudgetRequestDto> requests) {
        CampaignEntity campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("캠페인 정보 없음: id=" + campaignId));

        for (CampaignBudgetRequestDto req : requests) {
            CampaignBudgetEntity c = new CampaignBudgetEntity();
            c.setCampaign(campaign);
            c.setDeviceType(req.getDeviceType());
            c.setDeviceCount(req.getDeviceCount());
            c.setExposureTimeSlots(req.getExposureTimeSlots());
            c.setExposureCount(req.getExposureCount());
            c.setCampaignBudget(req.getCampaignBudget());
            c.setPremium(req.isPremium());

            campaignBudgetRepository.save(c);
        }

        User user = campaign.getBusiness().getUser();
        user.setProgressStep(AdvertisingProgressStep.BUDGET_ALLOCATED);
    }

    // 4단계 네이버 플레이스 데이터 받기
    public void createNaverPlace(Long campaignId, NaverPlaceRequestDto req){
        CampaignEntity campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("캠페인 없음: id=" + campaignId));

        NaverPlaceEntity c = new NaverPlaceEntity();
        c.setNaverPlaceUrl(req.getNaverPlaceUrl());
        c.setKeyword(req.getKeyword());
        c.setDescription(req.getDescription());
        c.setCampaign(campaign);

        naverPlaceRepository.save(c);

        User user = campaign.getBusiness().getUser();
        user.setProgressStep(AdvertisingProgressStep.MEDIA_UPLOADED);
    }

    // 4단계 네이버플레이스까지 완료한 사람
    public NaverPlaceResponseDto getNaverPlaceData(Long campaignId) {
        NaverPlaceEntity place = naverPlaceRepository.findByCampaignId(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("네이버 플레이스 정보 없음: campaignId=" + campaignId));

        return  NaverPlaceResponseDto.builder()
                .naverPlaceUrl(place.getNaverPlaceUrl())
                .keyword(place.getKeyword())
                .description(place.getDescription())
                .build();
    }

    //6단계
    public void updateProgressToBroadcast(Long campaignId) {
        CampaignEntity campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("캠페인 정보 없음: id=" + campaignId));

        User user = campaign.getBusiness().getUser(); // 조인 구조상 이렇게 타고 올라감
        user.setProgressStep(AdvertisingProgressStep.AD_BROADCAST);

        userRepository.save(user);
    }

    public void AdvertisingProgressStepAlter(String userId, AdvertisingProgressStep progressStep) {
        Long decodedUserId = idObfuscator.decode(userId);

        User user = userRepository.findById(decodedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + decodedUserId));

        user.setProgressStep(progressStep);
        // JPA 변경감지로 자동 flush
    }

    public AdvertisingResponseDto getAdvertisingProgressStep(String encryptedUserId){
        Long decodedUserId = idObfuscator.decode(encryptedUserId);

        User user = userRepository.findById(decodedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + decodedUserId));

        return AdvertisingResponseDto.builder()
                .progressStep(user.getProgressStep())
                .build();
    }
}
