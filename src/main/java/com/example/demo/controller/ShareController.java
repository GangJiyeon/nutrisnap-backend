package com.example.demo.controller;

import com.example.demo.common.ResponseClass;
import com.example.demo.common.Responses;
import com.example.demo.domain.UserAccount;
import com.example.demo.domain.ShareCreateRequest;
import com.example.demo.domain.ShareCreateResponse;
import com.example.demo.service.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 로그인한 사용자가 공유 링크를 만들고 취소하는 API. /api/** 라서 JWT 인증이 걸린다.
 * 실제 공개 열람은 PublicShareController(/api/public/shares) 쪽에서 처리한다.
 */
@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
public class ShareController {

    private final ShareService shareService;

    @PostMapping
    @Operation(summary = "공유 링크 생성", description = "category(nutrition/exercise/weight), payload(미리보기 데이터)를 전송하면 공유 토큰을 발급합니다. (작성자는 로그인 토큰 기준)")
    public ResponseEntity<ResponseClass<ShareCreateResponse>> createShare(@RequestBody ShareCreateRequest request, @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        request.setUserId(loginUser.getId());
        String token = shareService.createShare(request);
        if (token == null) {
            return Responses.of(HttpStatus.BAD_REQUEST, "error create share", null);
        }
        return Responses.of(HttpStatus.OK, "create share", new ShareCreateResponse(token));
    }

    @DeleteMapping("/{token}")
    @Operation(summary = "공유 링크 취소", description = "본인이 만든 공유 링크를 취소합니다 - token 전송 (로그인 토큰 기준 본인 확인)")
    public ResponseEntity<ResponseClass<Object>> revokeShare(@PathVariable String token, @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        boolean revoked = shareService.revokeShare(token, loginUser.getId());
        if (revoked) {
            return Responses.of(HttpStatus.OK, "revoke share", null);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error revoke share", null);
    }
}
