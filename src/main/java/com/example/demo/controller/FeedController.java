package com.example.demo.controller;

import com.example.demo.common.ResponseClass;
import com.example.demo.common.Responses;
import com.example.demo.domain.UserAccount;
import com.example.demo.domain.Feed;
import com.example.demo.domain.FeedRequest;
import com.example.demo.service.FeedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feeds")
@RequiredArgsConstructor
public class FeedController {

    private final FeedService feedService;

    @PostMapping
    @Operation(summary = "피드 등록", description = "피드를 등록합니다. - foodLogId(nullable), content, imageUrls 전송 (작성자는 로그인 토큰 기준)")
    public ResponseEntity<ResponseClass<Object>> addFeed(@RequestBody FeedRequest request, @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        request.setUserId(loginUser.getId());
        int cnt = feedService.addFeed(request);
        if (cnt > 0) {
            return Responses.of(HttpStatus.OK, "add feed", cnt);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error add feed", null);
    }

    @GetMapping
    @Operation(summary = "전체 피드 조회", description = "전체 피드를 페이지 단위로 조회합니다.")
    public ResponseEntity<ResponseClass<List<Feed>>> getAllFeeds(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<Feed> feeds = feedService.getAllFeeds(page, size);
        return Responses.of(HttpStatus.OK, "get all feeds", feeds);
    }

    @GetMapping("/my")
    @Operation(summary = "내 피드 조회", description = "로그인 토큰의 사용자 기준으로 본인 피드만 조회합니다.")
    public ResponseEntity<ResponseClass<List<Feed>>> getMyFeeds(
            @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<Feed> feeds = feedService.getMyFeeds(loginUser.getId(), page, size);
        return Responses.of(HttpStatus.OK, "get my feeds", feeds);
    }

    @GetMapping("/{feedId}")
    @Operation(summary = "피드 상세 조회", description = "feedId로 피드 상세 정보를 조회합니다.")
    public ResponseEntity<ResponseClass<Feed>> getFeed(@PathVariable Long feedId) {
        Feed feed = feedService.getFeed(feedId);
        if (feed == null) {
            return Responses.of(HttpStatus.NOT_FOUND, "feed not found", null);
        }
        return Responses.of(HttpStatus.OK, "get feed", feed);
    }

    @PutMapping("/{feedId}")
    @Operation(summary = "피드 수정", description = "피드를 수정합니다 - feedId, content, imageUrls 전송 (본인 피드만)")
    public ResponseEntity<ResponseClass<Object>> updateFeed(@PathVariable Long feedId, @RequestBody FeedRequest request, @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        request.setUserId(loginUser.getId());
        int cnt = feedService.updateFeed(feedId, request);
        if (cnt > 0) {
            return Responses.of(HttpStatus.OK, "update feed", cnt);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error update feed", null);
    }

    @DeleteMapping("/{feedId}")
    @Operation(summary = "피드 삭제", description = "피드를 삭제합니다 - feedId 전송 (본인 피드만)")
    public ResponseEntity<ResponseClass<Object>> deleteFeed(@PathVariable Long feedId, @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser) {
        int cnt = feedService.deleteFeed(feedId, loginUser.getId());
        if (cnt > 0) {
            return Responses.of(HttpStatus.OK, "delete feed", cnt);
        }
        return Responses.of(HttpStatus.BAD_REQUEST, "error delete feed", null);
    }
}