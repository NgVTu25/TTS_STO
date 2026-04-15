package com.TTS.Story.controller;

import com.TTS.Story.model.Bookmark;
import com.TTS.Story.model.Stories;
import com.TTS.Story.service.StoryService;
import com.google.cloud.firestore.Firestore;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequiredArgsConstructor
@RequestMapping("/stories")
public class StoryController {

    private final StoryService service;

    private final Firestore db;


    @PostMapping
    public void create(@RequestBody Stories story) throws Exception {
        service.createStory(story);
    }

    @GetMapping
    public List<Stories> list() throws Exception {
        return service.getStories();
    }

    @GetMapping("/{id}")
    public Stories detail(@PathVariable String id) throws Exception {
        return service.getById(id);
    }

    @PostMapping("/bookmarks")
    public void bookmark(@RequestBody Bookmark b) throws Exception {
        db.collection("bookmarks").add(b);
    }
}