package com.example.demo.service;

import com.example.demo.domain.Share;
import com.example.demo.domain.ShareCreateRequest;
import com.example.demo.mapper.ShareMapper;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShareServiceImpl implements ShareService {

    private static final long EXPIRE_DAYS = 30;
    private static final List<String> ALLOWED_CATEGORIES = List.of("nutrition", "exercise", "weight");

    private final ShareMapper shareMapper;
    private final Gson gson = new Gson();

    @Override
    public String createShare(ShareCreateRequest request) {
        if (request.getUserId() == null
                || request.getCategory() == null
                || !ALLOWED_CATEGORIES.contains(request.getCategory())
                || request.getPayload() == null) {
            return null;
        }

        Share share = new Share();
        share.setToken(generateToken());
        share.setUserId(request.getUserId());
        share.setCategory(request.getCategory());
        share.setPayload(gson.toJson(request.getPayload()));
        share.setExpiresAt(OffsetDateTime.now().plusDays(EXPIRE_DAYS));

        int cnt = shareMapper.insertShare(share);
        return cnt > 0 ? share.getToken() : null;
    }

    @Override
    public Share findShareByToken(String token) {
        return shareMapper.findShareByToken(token);
    }

    @Override
    public boolean revokeShare(String token, Long userId) {
        Share share = shareMapper.findShareByToken(token);
        if (share == null || userId == null || !userId.equals(share.getUserId())) {
            return false;
        }
        return shareMapper.revokeShare(token) > 0;
    }

    // UUID(하이픈 제거)로 32자 랜덤 토큰 생성. 순차 id를 외부에 노출하지 않기 위함.
    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
