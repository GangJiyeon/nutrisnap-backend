package com.example.demo.controller;

import com.example.demo.common.ResponseClass;
import com.example.demo.common.Responses;
import com.example.demo.domain.UserAccount;
import com.example.demo.domain.FeedLikeRequest;
import com.example.demo.domain.FeedLikeResponse;
import com.example.demo.service.FeedLikeService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feeds/{feedId}/likes")
@RequiredArgsConstructor
public class FeedLikeController {

    private final FeedLikeService feedLikeService;

    @PostMapping
    public ResponseEntity<ResponseClass<FeedLikeResponse>> toggle(
            @PathVariable Long feedId,
            @RequestBody FeedLikeRequest request,
            @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser){
        request.setUserId(loginUser.getId());
        FeedLikeResponse result = feedLikeService.toggleFeedLike(feedId, request);
        return Responses.of(HttpStatus.OK, "toggle feed like", result);
    }

    @GetMapping
    public ResponseEntity<ResponseClass<FeedLikeResponse>> getStatus(
            @PathVariable Long feedId,
            @Parameter(hidden = true) @RequestAttribute("loginUser") UserAccount loginUser){
        FeedLikeResponse result = feedLikeService.countFeedLike(feedId, loginUser.getId());
        return Responses.of(HttpStatus.OK, "get feed count", result);
    }
}
