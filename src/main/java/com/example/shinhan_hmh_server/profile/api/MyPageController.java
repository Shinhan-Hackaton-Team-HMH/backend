package com.example.shinhan_hmh_server.profile.api;

import com.example.shinhan_hmh_server.global.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mypage")
@Tag(name = "Video", description = "영상업로드")
@RequiredArgsConstructor
public class MyPageController {

//    @GetMapping("/view/{userId}")
//    public ResponseEntity<ApiResponse<MyPageResponseDto>> viewMypage(
//            @PathVariable String userId
//    ) {
//
//        return ResponseEntity.ok(new ApiResponse<>("success", null));
//    }


    //    @Operation(summary = "광고 영상 삭제")
//    @DeleteMapping("/delete/")
//    public ResponseEntity<ApiResponse<Void>> deleteVideo(
//
//    ) {
//
//        return ResponseEntity.ok(new ApiResponse<>("success", null));
//    }

}
