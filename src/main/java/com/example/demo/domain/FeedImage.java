package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedImage {
    private Long id;
    private Long feedId;
    private String imageUrl;
    private Short sortOrder;
    private OffsetDateTime createdAt;

}
