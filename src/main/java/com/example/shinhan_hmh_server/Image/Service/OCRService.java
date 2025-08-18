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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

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
        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();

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

        URL imageUrl = new URL("https://storage.googleapis.com/" + bucketName + "/" + fileName);
        return imageUrl.toString();
    }

    private String sanitize(String original) {
        if (original == null) return "file";
        return original.replaceAll("[^a-zA-Z0-9._-]", "_");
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


//    public String extractTextFromImageUrl(String imageUrl) throws Exception {
//        URL url = new URL(imageUrl);
//        ByteString imgBytes;
//        try (InputStream in = url.openStream()) {
//            imgBytes = ByteString.readFrom(in);
//        }
//
//        Image img = Image.newBuilder().setContent(imgBytes).build();
//        Feature feat = Feature.newBuilder().setType(Feature.Type.TEXT_DETECTION).build();
//        AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
//                .addFeatures(feat)
//                .setImage(img)
//                .build();
//        List<AnnotateImageRequest> requests = new ArrayList<>();
//        requests.add(request);
//
//        try (ImageAnnotatorClient client = ImageAnnotatorClient.create()) {
//            BatchAnnotateImagesResponse response = client.batchAnnotateImages(requests);
//            StringBuilder stringBuilder = new StringBuilder();
//            for (AnnotateImageResponse res : response.getResponsesList()) {
//                if (res.hasError()) {
//                    System.out.printf("Error: %s\n", res.getError().getMessage());
//                    return "Error detected";
//                }
//                stringBuilder.append(res.getFullTextAnnotation().getText());
//            }
//            return stringBuilder.toString();
//        }
//    }
}



