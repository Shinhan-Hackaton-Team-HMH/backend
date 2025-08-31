package com.example.shinhan_hmh_server.ocr.Service;

import com.example.shinhan_hmh_server.ocr.domain.BusinessEntity;
import com.example.shinhan_hmh_server.ocr.dto.BusinessResponseDto;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateRequestDto;
import com.example.shinhan_hmh_server.ocr.dto.BusinessUpdateResponseDto;
import com.example.shinhan_hmh_server.ocr.repository.BusinessRepository;
import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.cloud.vision.v1.*;
import com.google.protobuf.ByteString;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OCRService {

    @Value("${gcp.storage.bucket-name}")
    private String bucketName;

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.credentials.base64}")
    private String gcpKeyBase64;

    private final UserRepository userRepository;

    private final BusinessRepository businessRepository;

    public String uploadFile(MultipartFile file, Long userId) throws Exception {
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

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        BusinessEntity business = new BusinessEntity();
        business.setUser(user);
        business.setBiz_url(signedUrl.toString());

        businessRepository.save(business);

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
        return original.replaceAll("[^a-zA-Z0-9._-]", "_"); //
    }


    @Transactional
    public BusinessResponseDto processAndSave(Long userId, String imageUrl) throws Exception {

        String text = extractTextFromImageUrl(imageUrl);

        // text 전처리
        text = preprocessText(text);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // OCR 파싱
        String bizNumber = BizParser.parseBizNumber(text);
        String bizName = BizParser.parseBizName(text);
        String ownerName = BizParser.parseOwnerName(text);
        String address = BizParser.parseAddress(text);
        String bizType = BizParser.parseBizType(text);
        String bizSubtype = BizParser.parseBizSubtype(text);

        BusinessEntity entity = businessRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("BusinessEntity not found"));

        // DB 저장
        entity.setBiz_number(bizNumber);
        entity.setBiz_name(bizName);
        entity.setOwner_name(ownerName);
        entity.setAddress(address);
        entity.setBiz_type(bizType);
        entity.setBiz_subtype(bizSubtype);

        businessRepository.save(entity);

        BusinessResponseDto dto = new BusinessResponseDto(
                entity.getBizId(),
                (bizNumber == null) ? "" : bizNumber,
                (bizName == null) ? "" : bizName,
                (ownerName == null) ? "" : ownerName, // null 체크 추가
                (address == null) ? "" : address,
                (bizType == null) ? "" : bizType,
                (bizSubtype == null) ? "" : bizSubtype
        );

        return dto;
    }


    private static String preprocessText(String text) {
        return text
                .replaceAll("상\\s*호", "상호")
                .replaceAll("성\\s*명", "성명")
                .replaceAll("대\\s*표\\s*자", "대표자")
                .replaceAll("법\\s*인\\s*명", "법인명")
                .replaceAll("(?m)^호\\s*:", "상호:")
                .replaceAll("(?m)^명\\s*:", "성명:");
    }

    @Transactional
    public BusinessUpdateResponseDto updateBusinessAndCheckDeliberation(
            Long userId,
            Long businessId,
            BusinessUpdateRequestDto req
    ) {
        BusinessEntity entity = businessRepository.findByBizIdAndUserUserId(businessId, userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저의 사업체를 찾을 수 없습니다."));

        entity.updateFrom(req);

        boolean deliberation = isDeliberationRequired(req.getBiz_type(), req.getBiz_subtype());

        return new BusinessUpdateResponseDto(deliberation);
    }

    private boolean isDeliberationRequired(String bizType, String bizSubtype) {
        if (bizType == null && bizSubtype == null) return false;

        // 예: 대분류로 판단
        List<String> deliberationBizTypes = List.of("의료업", "유흥업", "약국", "총포류판매업");

        // 예: 소분류로도 별도 체크 가능
        List<String> deliberationBizSubtypes = List.of("성형외과", "정신과", "안마시술소");

        return deliberationBizTypes.contains(bizType) || deliberationBizSubtypes.contains(bizSubtype);
    }

}