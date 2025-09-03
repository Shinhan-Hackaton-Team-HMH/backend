package com.example.shinhan_hmh_server.video.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.video.dto.VideoCompleteResponseDto;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
import com.example.shinhan_hmh_server.video.service.GCSService;
import com.example.shinhan_hmh_server.video.service.TemplateVideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/video")
@Tag(name = "Video", description = "영상업로드")
@RequiredArgsConstructor
public class VideoController {

    private final GCSService gcsService;
    private final IdObfuscator idObfuscator;
    private final TemplateVideoService templateVideoService;

    // python -> Spring에서 사용
    @Operation(summary = "영상 업로드", description = "백엔드가 사용")
    @PostMapping("/upload/{bizId}/{userId}")
    public ResponseEntity<ApiResponse<VideoResponseDto>> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @PathVariable Long bizId,
            @PathVariable String userId)
    {
        long decodedUserId = idObfuscator.decode(userId);

        try {
            String videoUrl = gcsService.uploadAndSave(file, bizId, decodedUserId);
            ApiResponse<VideoResponseDto> response = new ApiResponse<>("video 업로드 성공", new VideoResponseDto(videoUrl));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("에러 메시지", null));
        }
    }

    // 영상 업로드 되었는지 확인하는 컨트롤러
    @Operation(summary = "영상 제작 완료 여부")
    @GetMapping("/{business}/{templateId}/{userId}")
    public ResponseEntity<ApiResponse<VideoCompleteResponseDto>> checkVideoCompleted(
            @Parameter(description = "사업자등록증")  @PathVariable("business") Long businessId,
            @Parameter(description = "광고 영상 ID")  @PathVariable("templateId") Long templateId,
            @Parameter(description = "암호화된 유저 ID")  @PathVariable String userId
    ) {
        long decodedUserId = idObfuscator.decode(userId);
        VideoCompleteResponseDto dto = templateVideoService.checkVideoCompleted(businessId, templateId, decodedUserId);
        return ResponseEntity.ok(new ApiResponse<>("success", dto));
    }

    // 만들어진 영상 url 보내주는 api
    @Operation(summary = "영상 url 반환")
    @GetMapping("/url/{templateId}/{userId}")
    public ResponseEntity<ApiResponse<VideoResponseDto>> sendVideoUrl(
            @Parameter(description = "광고 영상 ID") @PathVariable("templateId") Long templateId,
            @Parameter(description = "암호화된 유저 ID") @PathVariable String userId
    ) {
        long decodedUserId = idObfuscator.decode(userId);

        VideoResponseDto dto = templateVideoService.getVideoUrl(templateId, decodedUserId);

        return ResponseEntity.ok(new ApiResponse<>("success", dto));
    }

    @Operation(summary = "광고영상 조회수 count")
    @GetMapping("/cnt/{templateId}")
    public ResponseEntity<ApiResponse<Void>> countVideo(
            @Parameter(description = "광고 영상 ID") @PathVariable("templateId") Long templateId
    ) {
        templateVideoService.increaseCountByTemplateId(templateId);
        return ResponseEntity.ok(new ApiResponse<>("success", null));
    }

}


