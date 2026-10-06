package com.campusos.knowledge.storage;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
@ConditionalOnProperty(name = "campusos.storage.provider", havingValue = "minio")
public class MinioObjectStorageService implements ObjectStorageService {
    private final MinioClient client;
    private final String bucket;

    public MinioObjectStorageService(
            @Value("${campusos.storage.minio.endpoint}") String endpoint,
            @Value("${campusos.storage.minio.access-key}") String accessKey,
            @Value("${campusos.storage.minio.secret-key}") String secretKey,
            @Value("${campusos.storage.minio.bucket}") String bucket
    ) {
        this.client = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
        this.bucket = bucket;
    }

    @Override
    public String put(String key, MultipartFile file) throws IOException {
        try (InputStream input = file.getInputStream()) {
            ensureBucket();
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(key)
                    .stream(input, file.getSize(), -1L).contentType(file.getContentType()).build());
            return key;
        } catch (Exception exception) {
            throw new IOException("MinIO upload failed", exception);
        }
    }

    @Override
    public String putText(String key, String content, String contentType) throws IOException {
        byte[] bytes = (content == null ? "" : content).getBytes(StandardCharsets.UTF_8);
        try (InputStream input = new ByteArrayInputStream(bytes)) {
            ensureBucket();
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(key)
                    .stream(input, (long) bytes.length, -1L).contentType(contentType).build());
            return key;
        } catch (Exception exception) {
            throw new IOException("MinIO upload failed", exception);
        }
    }

    private void ensureBucket() throws Exception {
        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }
}
