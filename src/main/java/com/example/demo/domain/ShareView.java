package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 비로그인 사용자에게 공개되는 응답. id/token/userId는 절대 포함하지 않는다.
 */
@Data
@AllArgsConstructor
public class ShareView {
    private String category;
    private String payload;
    private OffsetDateTime createdAt;
}
