package com.example.demo.service;

import com.example.demo.domain.Share;
import com.example.demo.domain.ShareCreateRequest;

public interface ShareService {
    String createShare(ShareCreateRequest request);
    Share findShareByToken(String token);
    boolean revokeShare(String token, Long userId);
}
