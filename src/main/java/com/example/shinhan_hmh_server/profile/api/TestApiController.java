package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Test", description = "요청 테스트")
public class TestApiController {

    @Operation(summary = "프론트엔드 GET 요청 기본 호출 테스트")
    @GetMapping
    public ResponseEntity<ApiResponse> getTest() {
        log.info("프론트엔드 GET 요청 테스트 api 접속");

        ApiResponse apiResponse = new ApiResponse("호출 테스트 성공", null);
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(summary = "프론트엔드 POST 요청 기본 호출 테스트" , description = "파일 1개 업로드")
    @PostMapping("/post/test")
    public ResponseEntity<ApiResponse> postTest(@RequestParam("file") MultipartFile file) {
        log.info("프론트엔드 Post 요청 테스트 api 접속");


        log.info("단일 파일 업로드 테스트 API 호출");

        if (file != null && !file.isEmpty()) {
            log.info("파일 이름: {}", file.getOriginalFilename());
            log.info("파일 크기: {} bytes", file.getSize());
            log.info("파일 타입: {}", file.getContentType());
        } else {
            log.warn("파일이 비어 있음");
        }

        return ResponseEntity.ok(new ApiResponse("단일 파일 업로드 성공", null));
    }

    @Operation(summary = "프론트엔드 POST 요청 기본 호출 테스트" , description = "파일 여러개 업로드")
    @PostMapping(value = "/post/test/multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> postMultipleFiles(
            @RequestParam("files") List<MultipartFile> files) {

        log.info("여러 파일 업로드 테스트 API 호출");

        if (files != null && !files.isEmpty()) {
            log.info("받은 파일 개수 = {}", files.size());
            for (MultipartFile file : files) {
                log.info("파일 이름: {}", file.getOriginalFilename());
                log.info("파일 크기: {} bytes", file.getSize());
                log.info("파일 타입: {}", file.getContentType());
            }
        } else {
            log.warn("파일이 비어 있음");
        }

        return ResponseEntity.ok(new ApiResponse("여러 파일 업로드 성공", null));
    }
}
