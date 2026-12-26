package com.example.demo.service;

import com.example.demo.domain.FeedComment;
import com.example.demo.domain.FeedCommentResponse;
import com.example.demo.mapper.FeedCommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedCommentServiceImplTest {

    @Mock
    FeedCommentMapper feedCommentMapper;

    @InjectMocks
    FeedCommentServiceImpl feedCommentService;

    private FeedComment c(long id, Long parent) {
        return new FeedComment(id, 10L, 1L, parent, "c" + id, LocalDateTime.now());
    }

    @Test
    void getFeedComments_buildsTreeFromOneQuery() {
        when(feedCommentMapper.getFeedComments(10L)).thenReturn(List.of(
                c(1, null), c(2, null), c(3, 1L), c(4, 1L), c(5, 2L)));

        List<FeedCommentResponse> tree = feedCommentService.getFeedComments(10L);

        verify(feedCommentMapper, times(1)).getFeedComments(10L);
        assertThat(tree).extracting(FeedCommentResponse::getId).containsExactly(1L, 2L);
        assertThat(tree.get(0).getReplies()).extracting(FeedCommentResponse::getId).containsExactly(3L, 4L);
        assertThat(tree.get(1).getReplies()).extracting(FeedCommentResponse::getId).containsExactly(5L);
    }
}
