package com.example.shinhan_hmh_server.vidu.api;

import com.example.shinhan_hmh_server.global.util.IdObfuscator;
import com.example.shinhan_hmh_server.vidu.service.ViduService;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/vidu")
@Tag(name = "Vidu", description = "ViduAPI 사용하기")
@RequiredArgsConstructor
public class ViduController {
    private final ViduService viduService;

    @Operation(summary = "Vidu Callback API")
    @PostMapping("/callback")
    public ResponseEntity<Void> receiveViduCallback(@RequestBody JsonNode payload) {
        viduService.handleViduCallback(payload);
        return ResponseEntity.ok().build();
    }
}
