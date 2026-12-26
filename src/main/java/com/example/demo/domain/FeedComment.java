package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedComment {
    private Long id;
    private Long feedId;
    private Long userId;
    private Long parentCommentId; // 최상위 댓글이면 null
    private String content;
    private LocalDateTime createdAt;
}