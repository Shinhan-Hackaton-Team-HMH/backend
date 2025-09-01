package com.example.shinhan_hmh_server.temporary.service;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.ocr.repository.BusinessRepository;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.temporary.domain.CampaignEntity;
import com.example.shinhan_hmh_server.temporary.dto.CampaignRequestDto;
import com.example.shinhan_hmh_server.temporary.dto.CampaignResponseDto;
import com.example.shinhan_hmh_server.temporary.repository.CampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TemporaryStorageService {

    private final BusinessRepository businessRepository;
    private final CampaignRepository campaignRepository;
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

    // 2단계 광고 청약 데이터 보내기
    @Transactional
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
                .cityProvince(e.getCityProvince())
                .cityCountryDistrict(e.getCityCountryDistrict())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .budget(e.getBudget())
                .build();
    }
}
