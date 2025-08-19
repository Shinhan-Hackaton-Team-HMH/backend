package com.example.shinhan_hmh_server.video.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.video.domain.AiVideoEntity;
import com.example.shinhan_hmh_server.video.domain.TemplateVideoEntity;
import com.example.shinhan_hmh_server.video.repository.AiVideoRepository;
import com.example.shinhan_hmh_server.video.repository.TemplateVideoRepository;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class GCSService {

    @Value("${gcp.storage.bucket-name}")
    private String bucketName;

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.credentials.base64}")
    private String gcpKeyBase64;

    private final UserRepository userRepository;
    private final TemplateVideoRepository templateVideoRepository;
    private final AiVideoRepository aiVideoRepository;

    public String uploadAndSave(MultipartFile file, Long userId, String type) throws Exception {
        String url = uploadToGCS(file);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        switch (type.toLowerCase()) {
            case "template" -> {
                TemplateVideoEntity entity = new TemplateVideoEntity();
                entity.setUser(user);
                entity.setUrl(url);
                templateVideoRepository.save(entity);
            }
            case "ai" -> {
                AiVideoEntity entity = new AiVideoEntity();
                entity.setUser(user);
                entity.setUrl(url);
                aiVideoRepository.save(entity);
            }
            default -> throw new IllegalArgumentException("지원하지 않는 type입니다. [template | ai]");
        }

        return url;
    }

    // GCS 업로드 전용 함수
    private String uploadToGCS(MultipartFile file) throws Exception {
        String safeFilename = sanitize(file.getOriginalFilename());
        String fileName = UUID.randomUUID() + "-" + safeFilename;

        byte[] decodedKey = Base64.getDecoder().decode(gcpKeyBase64);
        ByteArrayInputStream credentialsStream = new ByteArrayInputStream(decodedKey);

        Storage storage = StorageOptions.newBuilder()
                .setProjectId(projectId)
                .setCredentials(ServiceAccountCredentials.fromStream(credentialsStream))
                .build()
                .getService();

        BlobId blobId = BlobId.of(bucketName, fileName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        storage.create(blobInfo, file.getBytes());

        URL signedUrl = storage.signUrl(
                blobInfo,
                7, TimeUnit.DAYS,
                Storage.SignUrlOption.withV4Signature()
        );

        return signedUrl.toString();
    }

    private String sanitize(String original) {
        if (original == null) return "file";
        return original.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
