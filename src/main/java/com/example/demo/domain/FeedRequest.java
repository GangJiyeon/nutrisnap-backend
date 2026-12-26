package com.example.demo.domain;

import lombok.Data;

import java.util.List;

@Data
public class FeedRequest {
    private Long userId;
    private Long foodLogId; // if not exist => null
    private String content;
    private List<String> imageUrls;
}
