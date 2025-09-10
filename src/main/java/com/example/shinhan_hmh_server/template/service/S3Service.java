package com.example.shinhan_hmh_server.template.service;

import com.example.shinhan_hmh_server.common.AdvertisingProgressStep;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.template.domain.TemplateImageEntity;
import com.example.shinhan_hmh_server.template.dto.ImageRequestDto;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.template.dto.TemplateImageRequestDto;
import com.example.shinhan_hmh_server.template.dto.VideoTemplateRequestDto;
import com.example.shinhan_hmh_server.template.repository.TemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;
    private final IdObfuscator idObfuscator;
    private final UserRepository userRepository;
    private final TemplateRepository templateRepository;
    private final PythonSyncService pythonSyncService;

    public List<ImageResponseDto> uploadAndSave(Long userId, Long videoTemplateId, List<MultipartFile> files) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found: " + userId));

        List<ImageResponseDto> result = new ArrayList<>(files.size());

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);

            // S3 업로드 -> URL
            String imageUrl = uploadFile(file);

            // 엔티티 저장 (순서 포함)
            TemplateImageEntity entity = new TemplateImageEntity();
            entity.setUser(user);
            entity.setVideoTemplate(videoTemplateId);
            entity.setImageTemplate(Long.valueOf(i));
            entity.setImgUrl(imageUrl);

            templateRepository.save(entity);

            result.add(new ImageResponseDto(
                    entity.getImgUrl(),
                    entity.getImageTemplate()
            ));
        }
        return result;
    }

    public String uploadFile(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";

            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID() + extension;

            // S3 업로드 요청 생성
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket("shinhan-hmh-files")
                    .key(fileName)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(
                    putObjectRequest,
                    RequestBody.fromBytes(file.getBytes())
            );

            // 업로드된 파일의 URL을 SDK로 생성
            GetUrlRequest getUrlRequest = GetUrlRequest.builder()
                    .bucket("shinhan-hmh-files")
                    .key(fileName)
                    .build();

            return s3Client.utilities().getUrl(getUrlRequest).toString();

        } catch (IOException e) {
            throw new RuntimeException("파일 업로드 중 오류 발생", e);
        }
    }

    @Transactional
    public String updateAdTexts(String userId, Long videoTemplateId, List<ImageRequestDto> images) {
        List<TemplateImageRequestDto> templateList = new ArrayList<>();
        long decodedUserId = idObfuscator.decode(userId);

        User user = userRepository.findById(decodedUserId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음: id=" + decodedUserId));
        user.setProgressStep(AdvertisingProgressStep.REVIEW_APPROVED);
        userRepository.save(user);

        BusinessEntity business = user.getBusiness();
        if (business == null || business.getBizId() == null) {
            throw new IllegalStateException("해당 사용자에 연결된 사업자(Business)가 없습니다. OCR 등록 먼저 진행하세요.");
        }
        Long bizId = business.getBizId();

        for (ImageRequestDto item : images) {
            templateRepository.findByUserUserIdAndVideoTemplateAndImageTemplate(
                    decodedUserId, videoTemplateId, item.getImageTemplate()
            ).ifPresent(entity -> {
                entity.setText1(item.getText1());
                entity.setText2(item.getText2());
                entity.setText3(item.getText3());

                templateRepository.save(entity);

                templateList.add(new TemplateImageRequestDto(
                        userId,
                        videoTemplateId,
                        entity.getImageTemplate(),
                        entity.getText1(),
                        entity.getText2(),
                        entity.getText3(),
                        entity.getViduUrl()
                ));
            });
        }

        String bgUrl = images.get(0).getImgUrl();

        VideoTemplateRequestDto requestDto = new VideoTemplateRequestDto(bgUrl, bizId, templateList);

        pythonSyncService.sendTemplateImages(requestDto);

        return null;
    }

}
