package com.example.demo.controller;

import com.example.demo.common.ResponseClass;
import com.example.demo.common.Responses;
import com.example.demo.domain.UserAccount;
import com.example.demo.domain.FeedCommentRequest;
import com.example.demo.domain.FeedCommentResponse;
import com.example.demo.service.FeedCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feeds/{feedId}/comments")
@RequiredArgsConstructor
public class FeedCommentController {

    private final FeedCommentService feedCommentService;

    @PostMapping
    @Operation(summary = "댓글/대댓글 등록", description = "content, parentCommentId(대댓글이면 부모 id, 아니면 null) 전송 (작성자는 로그인 토큰 기준)")
    public ResponseEntity<ResponseClass<Object>> addComment(
            @PathVariable Long feedId,
            @RequestBody FeedCommentRequest request,
            @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        request.setUserId(loginUser.getId());
        int cnt = feedCommentService.addFeedComment(feedId, request);
        if (cnt > 0) {
            return Responses.of(HttpStatus.OK, "add comment", cnt);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error add comment", null);
    }

    @GetMapping
    @Operation(summary = "댓글 목록 조회", description = "해당 피드의 댓글을 대댓글 포함 트리 구조로 조회합니다.")
    public ResponseEntity<ResponseClass<List<FeedCommentResponse>>> getComments(@PathVariable Long feedId) {
        List<FeedCommentResponse> comments = feedCommentService.getFeedComments(feedId);
        return Responses.of(HttpStatus.OK, "get comments", comments);
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "댓글 삭제", description = "본인 댓글만 삭제 가능합니다.")
    public ResponseEntity<ResponseClass<Object>> deleteComment(
            @PathVariable Long feedId,
            @PathVariable Long commentId,
            @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        int cnt = feedCommentService.deleteFeedComment(commentId, loginUser.getId());
        if (cnt > 0) {
            return Responses.of(HttpStatus.OK, "delete comment", cnt);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error delete comment", null);
    }
}