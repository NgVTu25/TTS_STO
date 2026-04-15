package com.TTS.Story.service;

import com.backblaze.b2.client.*;
import com.backblaze.b2.client.contentSources.*;
import com.backblaze.b2.client.structures.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.backblaze.b2.client.*;
import com.backblaze.b2.client.contentSources.B2ByteArrayContentSource;
import com.backblaze.b2.client.structures.B2FileVersion;
import com.backblaze.b2.client.structures.B2UploadFileRequest;


import javax.annotation.PreDestroy;

@Service
public class B2Service {

    private final B2StorageClient client;
    private final String bucketId;
    private final String bucketName;

    public B2Service(
            @Value("${b2.keyId}") String keyId,
            @Value("${b2.applicationKey}") String applicationKey,
            @Value("${b2.bucketId}") String bucketId,
            @Value("${b2.bucketName}") String bucketName) {

        this.bucketId = bucketId;
        this.bucketName = bucketName;
        this.client = B2StorageClientFactory
                .createDefaultFactory()
                .create(keyId, applicationKey, "TTS-App");
    }

    public String upload(byte[] data, String fileName) throws Exception {
        B2ContentSource source = B2ByteArrayContentSource.build(data);

        B2UploadFileRequest request = B2UploadFileRequest
                .builder(bucketId, fileName, "audio/mpeg", source)
                .build();

        B2FileVersion fileVersion = client.uploadSmallFile(request);

        return String.format("https://f000.backblazeb2.com/file/%s/%s",
                bucketName, fileVersion.getFileName());
    }

    @PreDestroy
    public void cleanup() {
        if (client != null) {
            client.close();
        }
    }
}