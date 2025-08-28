package com.example.shinhan_hmh_server.template.service;

import com.example.shinhan_hmh_server.template.domain.TemplateImageEntity;
import com.example.shinhan_hmh_server.template.dto.ImageRequestDto;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.template.dto.TemplateImageRequestDto;
import com.example.shinhan_hmh_server.template.repository.TemplateRepository;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;
    private final UserRepository userRepository;
    private final TemplateRepository imageRepository;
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
            entity.setUrl(imageUrl);

            imageRepository.save(entity);

            result.add(new ImageResponseDto(
                    entity.getUrl(),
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
    public String updateAdTexts(Long userId, Long videoTemplateId, List<ImageRequestDto> images) {
        List<TemplateImageRequestDto> templateList = new ArrayList<>();

        for (ImageRequestDto item : images) {
            imageRepository.findByUserUserIdAndVideoTemplateAndImageTemplate(
                    userId, videoTemplateId, item.getImageTemplate()
            ).ifPresent(entity -> {

                String[] texts = item.getAdText().split("\\n");

                entity.setText1(texts.length > 0 ? texts[0] : null);
                entity.setText2(texts.length > 1 ? texts[1] : null);
                entity.setText3(texts.length > 2 ? texts[2] : null);

                imageRepository.save(entity);

                templateList.add(new TemplateImageRequestDto(
                        userId,
                        videoTemplateId,
                        entity.getImageTemplate(),
                        entity.getText1(),
                        entity.getText2(),
                        entity.getText3(),
                        entity.getUrl()
                ));
            });
        }

        return pythonSyncService.sendTemplateImages(templateList);
    }

    public String upload(InputStream inputStream, String fileName, String contentType) {
        try {
            byte[] bytes = inputStream.readAllBytes();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket("shinhan-hmh-files")
                    .key(fileName)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(bytes));

            GetUrlRequest getUrlRequest = GetUrlRequest.builder()
                    .bucket("shinhan-hmh-files")
                    .key(fileName)
                    .build();

            return s3Client.utilities().getUrl(getUrlRequest).toString();

        } catch (IOException e) {
            throw new RuntimeException("S3 업로드 중 오류 발생", e);
        }
    }



}
