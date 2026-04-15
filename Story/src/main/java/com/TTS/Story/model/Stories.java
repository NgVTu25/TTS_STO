package com.TTS.Story.model;


import com.google.cloud.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stories {
    private String id;
    private String title;
    private String content;
    private String authorId;
    private Boolean isAudioReady;
    private String audioUrl;
    private Timestamp createdAt;

    public Instant getCreatedAtInstant() {
        return createdAt != null ? createdAt.toSqlTimestamp().toInstant() : null;
    }
}
