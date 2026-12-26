package com.example.demo.service;

import com.example.demo.domain.Feed;
import com.example.demo.domain.FeedImage;
import com.example.demo.mapper.FeedImageMapper;
import com.example.demo.mapper.FeedMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedServiceImplTest {

    @Mock
    FeedMapper feedMapper;

    @Mock
    FeedImageMapper feedImageMapper;

    @InjectMocks
    FeedServiceImpl feedService;

    private Feed feed(long id) {
        Feed f = new Feed();
        f.setId(id);
        f.setUserId(1L);
        return f;
    }

    private FeedImage image(long feedId, String url) {
        FeedImage i = new FeedImage();
        i.setFeedId(feedId);
        i.setImageUrl(url);
        return i;
    }

    @Test
    void getAllFeeds_loadsImagesForWholePageInOneQuery() {
        when(feedMapper.findAllFeeds(20, 0)).thenReturn(List.of(feed(1), feed(2), feed(3)));
        when(feedImageMapper.findImagesByFeedIds(List.of(1L, 2L, 3L))).thenReturn(List.of(
                image(1, "a.jpg"), image(1, "b.jpg"), image(3, "c.jpg")));

        List<Feed> feeds = feedService.getAllFeeds(0, 20);

        verify(feedMapper, times(1)).findAllFeeds(20, 0);
        verify(feedImageMapper, times(1)).findImagesByFeedIds(anyList());
        verify(feedImageMapper, never()).findImagesByFeedId(anyLong());
        assertThat(feeds.get(0).getImageUrls()).containsExactly("a.jpg", "b.jpg");
        assertThat(feeds.get(1).getImageUrls()).isEmpty();
        assertThat(feeds.get(2).getImageUrls()).containsExactly("c.jpg");
    }

    @Test
    void getAllFeeds_emptyPageSkipsImageQuery() {
        when(feedMapper.findAllFeeds(20, 0)).thenReturn(List.of());

        assertThat(feedService.getAllFeeds(0, 20)).isEmpty();
        verifyNoInteractions(feedImageMapper);
    }
}
