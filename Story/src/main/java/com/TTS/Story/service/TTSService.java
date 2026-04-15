package com.TTS.Story.service;

import com.TTS.Story.model.Stories;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.texttospeech.v1.*;
import com.google.firebase.cloud.FirestoreClient;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class TTSService {

    private final Firestore db = FirestoreClient.getFirestore();
    private final B2Service b2Service;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .build();
    }

    public byte[] getAudioBytes(String text) {
        try {
            if (text.length() > 200) {
                text = text.substring(0, 200);
            }

            String encodedText = URLEncoder.encode(text, StandardCharsets.UTF_8);
            String url = "https://translate.google.com/translate_tts?ie=UTF-8&q="
                    + encodedText + "&tl=vi&client=tw-ob";

            return webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String generateAudio(String storyId) throws Exception {

        DocumentReference ref = db.collection("stories").document(storyId);
        DocumentSnapshot doc = ref.get().get();

        if (!doc.exists()) {
            throw new RuntimeException("Story not found");
        }

        Stories story = doc.toObject(Stories.class);

        if (story == null) {
            throw new RuntimeException("Story data is invalid");
        }

        if (Boolean.TRUE.equals(story.getIsAudioReady())) {
            return story.getAudioUrl();
        }

        String audioUrl = callTTSAndUpload(story.getContent(), storyId);

        ref.update("audioUrl", audioUrl);
        ref.update("isAudioReady", true);

        return audioUrl;
    }

    private String callTTSAndUpload(String text, String id) {
        try (TextToSpeechClient client = TextToSpeechClient.create()) {

            SynthesisInput input = SynthesisInput.newBuilder()
                    .setText(text)
                    .build();

            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode("vi-VN")
                    .setSsmlGender(SsmlVoiceGender.NEUTRAL)
                    .build();

            AudioConfig config = AudioConfig.newBuilder()
                    .setAudioEncoding(AudioEncoding.MP3)
                    .build();

            SynthesizeSpeechResponse response =
                    client.synthesizeSpeech(input, voice, config);

            byte[] audioBytes = response.getAudioContent().toByteArray();

            String fileName = "audio/" + id + ".mp3";

            return b2Service.upload(audioBytes, fileName);

        } catch (Exception e) {
            throw new RuntimeException("TTS failed", e);
        }
    }
}
