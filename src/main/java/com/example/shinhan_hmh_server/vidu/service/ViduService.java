package com.example.shinhan_hmh_server.vidu.service;

import com.example.shinhan_hmh_server.profile.domain.User;
import com.example.shinhan_hmh_server.profile.repository.UserRepository;
import com.example.shinhan_hmh_server.profile.service.UserService;
import com.example.shinhan_hmh_server.template.domain.TemplateImageEntity;
import com.example.shinhan_hmh_server.template.dto.ImageResponseDto;
import com.example.shinhan_hmh_server.template.service.S3Service;
import com.example.shinhan_hmh_server.vidu.domain.ViduEntity;
import com.example.shinhan_hmh_server.vidu.repository.ViduRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ViduService {

    private final ViduRepository viduRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    public List<ImageResponseDto> viduImageUpdate(Long userId, List<MultipartFile> files) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("user not found: " + userId));

        List<ImageResponseDto> result = new ArrayList<>(files.size());

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);

            // S3 업로드 -> URL
            String imageUrl = s3Service.uploadFile(file);

            // 엔티티 저장 (순서 포함)
            ViduEntity entity = new ViduEntity();
            entity.setUser(user);
            entity.setImageTemplate(Long.valueOf(i));
            entity.setUrl(imageUrl);

            viduRepository.save(entity);

            result.add(new ImageResponseDto(
                    entity.getUrl(),
                    entity.getImageTemplate()
            ));
        }
        return result;
    }
}
