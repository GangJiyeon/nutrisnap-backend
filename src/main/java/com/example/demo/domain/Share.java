package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Share {

    private Long id;
    private String token;
    private Long userId;
    private String category;        // 'nutrition' | 'exercise' | 'weight'
    private String payload;         // 공유 시점 미리보기 데이터 스냅샷 (jsonb, JSON 문자열로 다룸)
    private OffsetDateTime createdAt;
    private OffsetDateTime expiresAt;
    private OffsetDateTime revokedAt;
}
