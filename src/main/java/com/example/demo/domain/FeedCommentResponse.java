package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedCommentResponse {
    private Long id;
    private Long userId;
    private String content;
    private LocalDateTime createdAt;
    private List<FeedCommentResponse> replies = new ArrayList<>(); // 대댓글 목록
}