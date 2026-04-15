package com.TTS.Story.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@Builder
public class Bookmark {
    private String id;
    private String userId;
    private String storyId;
}