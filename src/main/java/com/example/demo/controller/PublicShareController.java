package com.example.demo.controller;

import com.example.demo.common.ResponseClass;
import com.example.demo.common.Responses;
import com.example.demo.domain.Share;
import com.example.demo.domain.ShareView;
import com.example.demo.service.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

/**
 * 비로그인 사용자(친구)가 공유 링크로 들어와서 보는 API.
 * /api/public/** 는 WebConfig에서 JWT 인터셉터 제외 경로로 등록되어 있어야 한다.
 */
@RestController
@RequestMapping("/api/public/shares")
@RequiredArgsConstructor
public class PublicShareController {

    private final ShareService shareService;

    @GetMapping("/{token}")
    @Operation(summary = "공유 콘텐츠 조회 (비로그인)", description = "공유 토큰으로 공개된 미리보기 데이터를 조회합니다. 없으면 404, 취소/만료되었으면 410을 status로 내려줍니다.")
    public ResponseEntity<ResponseClass<ShareView>> getSharedContent(@PathVariable String token) {
        Share share = shareService.findShareByToken(token);

        if (share == null) {
            return Responses.of(HttpStatus.NOT_FOUND, "share not found", null);
        }
        if (share.getRevokedAt() != null || share.getExpiresAt().isBefore(OffsetDateTime.now())) {
            return Responses.of(HttpStatus.GONE, "share expired", null);
        }

        ShareView view = new ShareView(share.getCategory(), share.getPayload(), share.getCreatedAt());
        return Responses.of(HttpStatus.OK, "get share", view);
    }
}
