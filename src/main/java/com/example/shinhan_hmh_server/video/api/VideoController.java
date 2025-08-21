package com.example.shinhan_hmh_server.video.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.video.dto.VideoResponseDto;
import com.example.shinhan_hmh_server.video.service.GCSService;
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(summary = "영상 업로드", description = "영상 GCS에 업로드 후 url로 반환")
    @PostMapping("/upload/{type}/{userId}")
    public ResponseEntity<ApiResponse<VideoResponseDto>> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @PathVariable String userId,
            @PathVariable String type)
    {
        long decodedUserId = idObfuscator.decode(userId);

        try {
            String videoUrl = gcsService.uploadAndSave(file, decodedUserId, type);
            ApiResponse<VideoResponseDto> response = new ApiResponse<>("video 업로드 성공", new VideoResponseDto(videoUrl));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>("에러 메시지", null));
        }
    }
}


