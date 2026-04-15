package com.TTS.Story.service;

import com.TTS.Story.model.Stories;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.cloud.FirestoreClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final Firestore db;

    public void createStory(Stories story) throws Exception {
        story.setCreatedAt(Timestamp.ofTimeMicroseconds(System.currentTimeMillis()));
        story.setIsAudioReady(false);

        db.collection("stories")
                .add(story);
    }

    public List<Stories> getStories() throws Exception {
        List<Stories> list = new ArrayList<>();

        ApiFuture<QuerySnapshot> future =
                db.collection("stories")
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .get();

        for (DocumentSnapshot doc : future.get().getDocuments()) {
            Stories s = doc.toObject(Stories.class);
            s.setId(doc.getId());
            list.add(s);
        }

        return list;
    }

    public Stories getById(String id) throws Exception {
        DocumentSnapshot doc =
                db.collection("stories").document(id).get().get();

        Stories s = doc.toObject(Stories.class);
        s.setId(doc.getId());
        return s;
    }
}