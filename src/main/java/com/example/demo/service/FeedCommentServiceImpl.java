package com.example.demo.service;

import com.example.demo.domain.FeedComment;
import com.example.demo.domain.FeedCommentRequest;
import com.example.demo.domain.FeedCommentResponse;
import com.example.demo.mapper.FeedCommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedCommentServiceImpl implements FeedCommentService {

    private final FeedCommentMapper feedCommentMapper;

    @Override
    @Transactional
    public int addFeedComment(Long feedId, FeedCommentRequest request) {
        FeedComment comment = new FeedComment();
        comment.setFeedId(feedId);
        comment.setUserId(request.getUserId());
        comment.setParentCommentId(request.getParentCommentId());
        comment.setContent(request.getContent());

        return feedCommentMapper.addFeedComment(comment);
    }

    @Override
    @Transactional
    public int deleteFeedComment(Long commentId, Long userId) {
        return feedCommentMapper.deleteFeedComment(commentId, userId);
    }

    @Override
    public List<FeedCommentResponse> getFeedComments(Long feedId) {
        List<FeedComment> flatComments = feedCommentMapper.getFeedComments(feedId);
        return buildCommentTree(flatComments);
    }

    // flat 리스트를 부모-자식 트리 구조로 조립
    private List<FeedCommentResponse> buildCommentTree(List<FeedComment> flatComments) {
        Map<Long, FeedCommentResponse> responseMap = new HashMap<>();
        List<FeedCommentResponse> topLevel = new ArrayList<>();

        // 1단계: 모든 댓글을 Response로 변환해서 id 기준으로 맵에 저장
        for (FeedComment c : flatComments) {
            FeedCommentResponse response = new FeedCommentResponse(
                    c.getId(), c.getUserId(), c.getContent(), c.getCreatedAt(), new ArrayList<>());
            responseMap.put(c.getId(), response);
        }

        // 2단계: parentCommentId 기준으로 부모의 replies에 넣거나, 최상위 리스트에 넣음
        for (FeedComment c : flatComments) {
            FeedCommentResponse response = responseMap.get(c.getId());
            if (c.getParentCommentId() == null) {
                topLevel.add(response);
            } else {
                FeedCommentResponse parent = responseMap.get(c.getParentCommentId());
                if (parent != null) {
                    parent.getReplies().add(response);
                }
            }
        }

        return topLevel;
    }
}