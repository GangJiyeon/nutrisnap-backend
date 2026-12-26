package com.example.demo.service;

import com.example.demo.domain.*;
import com.example.demo.mapper.FeedImageMapper;
import com.example.demo.mapper.FeedMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedServiceImpl implements FeedService {

    private final FeedMapper feedMapper;
    private final FeedImageMapper feedImageMapper;

    @Override
    @Transactional
    public int addFeed(FeedRequest request) {
        Feed feed = new Feed();
        feed.setUserId(request.getUserId());
        feed.setFoodLogId(request.getFoodLogId());
        feed.setContent(request.getContent());
        int cnt = feedMapper.insertFeed(feed);
        if (cnt > 0) {
            saveImages(feed.getId(), request.getImageUrls());
        }
        return cnt;
    }

    @Override
    public List<Feed> getAllFeeds(int page, int size) {
        List<Feed> feeds = feedMapper.findAllFeeds(size, page * size);
        attachImages(feeds);
        return feeds;
    }

    @Override
    public List<Feed> getMyFeeds(Long userId, int page, int size) {
        List<Feed> feeds = feedMapper.findFeedsByUserId(userId, size, page * size);
        attachImages(feeds);
        return feeds;
    }

    @Override
    public Feed getFeed(Long id) {
        Feed feed = feedMapper.findFeedById(id);
        if (feed == null) return null;
        feed.setImageUrls(feedImageMapper.findImagesByFeedId(id).stream()
                .map(FeedImage::getImageUrl)
                .collect(Collectors.toList()));
        return feed;
    }

    @Override
    @Transactional
    public int updateFeed(Long id, FeedRequest request) {
        Feed feed = feedMapper.findFeedById(id);
        if (feed == null || !feed.getUserId().equals(request.getUserId())) {
            return 0;
        }
        int cnt = feedMapper.updateFeedContent(id, request.getContent());
        if (cnt > 0) {
            feedImageMapper.deleteImagesByFeedId(id);
            saveImages(id, request.getImageUrls());
        }
        return cnt;
    }

    @Override
    @Transactional
    public int deleteFeed(Long id, Long userId) {
        Feed feed = feedMapper.findFeedById(id);
        if (feed == null || !feed.getUserId().equals(userId)) {
            return 0;
        }
        feedImageMapper.deleteImagesByFeedId(id);
        return feedMapper.deleteFeed(id);
    }

    private void saveImages(Long feedId, List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) return;
        List<FeedImage> images = new ArrayList<>();
        short order = 0;
        for (String url : imageUrls) {
            FeedImage img = new FeedImage();
            img.setFeedId(feedId);
            img.setImageUrl(url);
            img.setSortOrder(order++);
            images.add(img);
        }
        feedImageMapper.insertImages(images);
    }

    private void attachImages(List<Feed> feeds) {
        if (feeds.isEmpty()) return;
        List<Long> feedIds = feeds.stream().map(Feed::getId).collect(Collectors.toList());
        List<FeedImage> allImages = feedImageMapper.findImagesByFeedIds(feedIds);
        Map<Long, List<String>> imagesByFeedId = allImages.stream()
                .collect(Collectors.groupingBy(FeedImage::getFeedId,
                        Collectors.mapping(FeedImage::getImageUrl, Collectors.toList())));
        feeds.forEach(f -> f.setImageUrls(imagesByFeedId.getOrDefault(f.getId(), List.of())));
    }
}