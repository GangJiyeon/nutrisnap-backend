package com.example.demo.service;

import com.example.demo.domain.FeedCommentRequest;
import com.example.demo.domain.FeedCommentResponse;

import java.util.List;

public interface FeedCommentService {
    int addFeedComment(Long feedId, FeedCommentRequest request);
    int deleteFeedComment(Long commentId, Long userId);
    List<FeedCommentResponse> getFeedComments(Long feedId);
}