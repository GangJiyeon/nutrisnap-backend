package com.example.demo.service;

import com.example.demo.domain.FeedLikeRequest;
import com.example.demo.domain.FeedLikeResponse;
import org.apache.ibatis.annotations.Param;

public interface FeedLikeService {
    FeedLikeResponse toggleFeedLike(Long feedId, FeedLikeRequest request);
    FeedLikeResponse countFeedLike(Long feedId, Long userId);

}
