package com.example.demo.mapper;

import com.example.demo.domain.FeedComment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FeedCommentMapper {
    int addFeedComment(FeedComment comment);
    int deleteFeedComment(@Param("commentId") Long commentId, @Param("userId") Long userId);
    List<FeedComment> getFeedComments(@Param("feedId") Long feedId);
}