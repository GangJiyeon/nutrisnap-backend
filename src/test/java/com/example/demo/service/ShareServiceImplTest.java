package com.example.demo.service;

import com.example.demo.domain.Share;
import com.example.demo.domain.ShareCreateRequest;
import com.example.demo.mapper.ShareMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShareServiceImplTest {

    @Mock
    ShareMapper shareMapper;

    @InjectMocks
    ShareServiceImpl shareService;

    private ShareCreateRequest request(String category) {
        ShareCreateRequest r = new ShareCreateRequest();
        r.setUserId(1L);
        r.setCategory(category);
        r.setPayload(Map.of("kcal", 520));
        return r;
    }

    @Test
    void createShare_issues32CharTokenWith30DayExpiry() {
        when(shareMapper.insertShare(any())).thenReturn(1);

        String token = shareService.createShare(request("nutrition"));

        ArgumentCaptor<Share> saved = ArgumentCaptor.forClass(Share.class);
        verify(shareMapper).insertShare(saved.capture());
        assertThat(token).hasSize(32).matches("[0-9a-f]{32}");
        assertThat(saved.getValue().getExpiresAt())
                .isBetween(OffsetDateTime.now().plusDays(30).minusMinutes(1), OffsetDateTime.now().plusDays(30).plusMinutes(1));
    }

    @Test
    void createShare_rejectsUnknownCategory() {
        assertThat(shareService.createShare(request("diary"))).isNull();
        verifyNoInteractions(shareMapper);
    }

    @Test
    void revokeShare_onlyOwnerCanRevoke() {
        Share share = new Share();
        share.setToken("t");
        share.setUserId(1L);
        when(shareMapper.findShareByToken("t")).thenReturn(share);

        assertThat(shareService.revokeShare("t", 2L)).isFalse();
        verify(shareMapper, never()).revokeShare(anyString());

        when(shareMapper.revokeShare("t")).thenReturn(1);
        assertThat(shareService.revokeShare("t", 1L)).isTrue();
    }
}
