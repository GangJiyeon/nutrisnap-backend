package com.example.demo.mapper;

import com.example.demo.domain.FeedImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FeedImageMapper {

    void insertImages(@Param("images") List<FeedImage> images);
    List<FeedImage> findImagesByFeedId(@Param("feedId") Long feedId);
    List<FeedImage> findImagesByFeedIds(@Param("feedIds") List<Long> feedIds);
    void deleteImagesByFeedId(@Param("feedId") Long feedId);
}
