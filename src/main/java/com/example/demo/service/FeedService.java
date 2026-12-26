package com.example.demo.service;

import com.example.demo.domain.Feed;
import com.example.demo.domain.FeedRequest;

import java.util.List;

public interface FeedService {
    int addFeed(FeedRequest request);
    List<Feed> getAllFeeds(int page, int size);
    List<Feed> getMyFeeds(Long userId, int page, int size);
    Feed getFeed(Long id);
    int updateFeed(Long id, FeedRequest request);
    int deleteFeed(Long id, Long userId);
}
