package com.example.shinhan_hmh_server.Image.Service;

import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.google.cloud.storage.Acl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class OCRService {

    @Value("${gcp.storage.bucket-name}")
    private String bucketName;

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.credentials.base64}")
    private String gcpKeyBase64;

    public String uploadFile(MultipartFile file) throws Exception {
        String originalFilename = file.getOriginalFilename();
        String safeFilename = sanitize(originalFilename);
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

    public String extractTextFromImageUrl(String imageUrl) throws Exception {
        // 이미지 읽기
        ByteString imgBytes;
        try (InputStream in = new URL(imageUrl).openStream()) {
            imgBytes = ByteString.readFrom(in);
        }

        // Vision 요청 구성
        Image img = Image.newBuilder().setContent(imgBytes).build();
        Feature feat = Feature.newBuilder().setType(Feature.Type.TEXT_DETECTION).build();
        AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                .addFeatures(feat)
                .setImage(img)
                .build();

        // 인증 키 주입
        byte[] decodedKey = Base64.getDecoder().decode(gcpKeyBase64);
        ServiceAccountCredentials credentials = ServiceAccountCredentials.fromStream(new ByteArrayInputStream(decodedKey));
        ImageAnnotatorSettings settings = ImageAnnotatorSettings.newBuilder()
                .setCredentialsProvider(() -> credentials)
                .build();

        // Vision 클라이언트 생성
        try (ImageAnnotatorClient client = ImageAnnotatorClient.create(settings)) {
            BatchAnnotateImagesResponse response = client.batchAnnotateImages(List.of(request));
            StringBuilder sb = new StringBuilder();
            for (AnnotateImageResponse res : response.getResponsesList()) {
                if (res.hasError()) {
                    log.error("Vision API Error: {}", res.getError().getMessage());
                    return "OCR 실패: " + res.getError().getMessage();
                }
                sb.append(res.getFullTextAnnotation().getText());
            }
            return sb.toString();
        }
    }

    // 파일 이름에 한글 있는 경우
    private String sanitize(String original) {
        if (original == null) return "file";
        return original.replaceAll("[^a-zA-Z0-9._-]", "_"); // 한글/특수문자 → _
    }

}



