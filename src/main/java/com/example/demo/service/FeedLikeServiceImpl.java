package com.example.demo.service;

import com.example.demo.domain.FeedLikeRequest;
import com.example.demo.domain.FeedLikeResponse;
import com.example.demo.mapper.FeedLikeMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedLikeServiceImpl implements FeedLikeService{

    private final FeedLikeMapper feedLikeMapper;

    @Override
    @Transactional
    public FeedLikeResponse toggleFeedLike(Long feedId, FeedLikeRequest request){
        Long userId = request.getUserId();
        boolean alreadyLiked = feedLikeMapper.existsFeedLike(feedId, userId);

        if(alreadyLiked){
            feedLikeMapper.deleteFeedLike(feedId, userId);
        }else {
            feedLikeMapper.addFeedLike(feedId, userId);
        }

        long count = feedLikeMapper.countFeedLike(feedId);
        boolean nowLiked = !alreadyLiked;
        return new FeedLikeResponse(feedId, count, nowLiked);

    }

    @Override
    public FeedLikeResponse countFeedLike(Long feedId, Long userId){
        long count = feedLikeMapper.countFeedLike(feedId);
        boolean liked = feedLikeMapper.existsFeedLike(feedId, userId);
        return new FeedLikeResponse(feedId, count, liked);
    }

}
