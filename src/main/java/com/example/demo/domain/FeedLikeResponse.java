package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FeedLikeResponse {
    private Long feedId;
    private Long likeCount;
    private boolean likedByMe;
}
