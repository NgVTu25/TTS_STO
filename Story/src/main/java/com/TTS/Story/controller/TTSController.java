package com.TTS.Story.controller;

import com.TTS.Story.service.TTSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tts")
public class TTSController {

    @Autowired
    private TTSService ttsService;

    @PostMapping("/{id}")
    public String tts(@PathVariable String id) throws Exception {
        return ttsService.generateAudio(id);
    }
}