package com.example.demo.mapper;

import com.example.demo.domain.Feed;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FeedMapper {
    int insertFeed(Feed feed);
    List<Feed> findAllFeeds(@Param("limit") int limit, @Param("offset") int offset);
    List<Feed> findFeedsByUserId(@Param("userId") Long userId,
                                 @Param("limit") int limit,
                                 @Param("offset") int offset);
    Feed findFeedById(@Param("id") Long id);
    int updateFeedContent(@Param("id") Long id, @Param("content") String content);
    int deleteFeed(@Param("id") Long id);
}
