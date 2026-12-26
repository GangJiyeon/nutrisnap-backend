package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Feed {

    private Long id;
    private Long userId;
    private Long foodLogId;             // nullable
    private String content;
    private OffsetDateTime createdAt;
    private List<String> imageUrls;     // This is not DB column
                                        // assembling and filling whe inquiring
}
