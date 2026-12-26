package com.example.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data   // getter, setter, toString, equals...
@NoArgsConstructor
@AllArgsConstructor
public class FeedLike {

    private Long id;
    private Long feedId;
    private Long userId;
    private OffsetDateTime createdAt;
}
