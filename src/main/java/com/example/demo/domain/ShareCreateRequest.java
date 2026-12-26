package com.example.demo.domain;

import lombok.Data;

@Data
public class ShareCreateRequest {
    private Long userId;
    private String category;   // 'nutrition' | 'exercise' | 'weight'
    private Object payload;    // 프론트에서 만든 미리보기 데이터. 그대로 JSON 문자열로 변환해서 저장
}
