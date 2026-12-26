package com.example.demo.domain;

import lombok.Data;

@Data
public class FeedCommentRequest {
    private Long userId;
    private Long parentCommentId; // 대댓글이면 부모 댓글 id, 최상위면 null
    private String content;
}