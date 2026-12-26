package com.example.demo.controller;

import com.example.demo.domain.Share;
import com.example.demo.service.ShareService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PublicShareControllerTest {

    ShareService shareService = mock(ShareService.class);
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new PublicShareController(shareService)).build();
    }

    private Share share(OffsetDateTime expiresAt, OffsetDateTime revokedAt) {
        Share s = new Share();
        s.setCategory("nutrition");
        s.setPayload("{}");
        s.setCreatedAt(OffsetDateTime.now().minusDays(1));
        s.setExpiresAt(expiresAt);
        s.setRevokedAt(revokedAt);
        return s;
    }

    @Test
    void missingToken_returns404() throws Exception {
        when(shareService.findShareByToken("none")).thenReturn(null);
        mvc.perform(get("/api/public/shares/none"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void revokedShare_returns410() throws Exception {
        when(shareService.findShareByToken("r")).thenReturn(share(OffsetDateTime.now().plusDays(10), OffsetDateTime.now()));
        mvc.perform(get("/api/public/shares/r"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.status").value(410));
    }

    @Test
    void expiredShare_returns410() throws Exception {
        when(shareService.findShareByToken("e")).thenReturn(share(OffsetDateTime.now().minusMinutes(1), null));
        mvc.perform(get("/api/public/shares/e"))
                .andExpect(status().isGone());
    }

    @Test
    void validShare_returns200() throws Exception {
        when(shareService.findShareByToken("ok")).thenReturn(share(OffsetDateTime.now().plusDays(10), null));
        mvc.perform(get("/api/public/shares/ok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.category").value("nutrition"));
    }
}
