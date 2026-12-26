package com.example.demo.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * 응답 본문의 status와 실제 HTTP 상태 코드를 같게 맞추기 위한 헬퍼.
 * 기존 ResponseClass 형식(status, msg, data)은 그대로 유지한다.
 */
public final class Responses {

    private Responses() {
    }

    public static <T> ResponseEntity<ResponseClass<T>> of(HttpStatus status, String msg, T data) {
        return ResponseEntity.status(status).body(new ResponseClass<>(status.value(), msg, data));
    }
}
