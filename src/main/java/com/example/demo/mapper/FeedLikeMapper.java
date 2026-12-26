package com.example.demo.mapper;


import org.apache.ibatis.annotations.Param;

public interface FeedLikeMapper {
    int addFeedLike(@Param("feedId") Long feedId, @Param("userId") Long userId);
    int deleteFeedLike(@Param("feedId") Long feedId, @Param("userId") Long userId);
    int countFeedLike(@Param("feedId") Long feedId);
    boolean existsFeedLike(@Param("feedId") Long feedId, @Param("userId") Long userId);  // 추가

}
