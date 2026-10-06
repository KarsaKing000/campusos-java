package com.campusos.knowledge.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@Primary
@ConditionalOnProperty(name = "campusos.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalObjectStorageService implements ObjectStorageService {
    private final Path root;

    public LocalObjectStorageService(@Value("${campusos.storage.local-root:.local-data/uploads}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    @Override
    public String put(String key, MultipartFile file) throws IOException {
        Path target = safePath(key);
        Files.createDirectories(target.getParent());
        file.transferTo(target);
        return key;
    }

    @Override
    public String putText(String key, String content, String contentType) throws IOException {
        Path target = safePath(key);
        Files.createDirectories(target.getParent());
        Files.writeString(target, content == null ? "" : content);
        return key;
    }

    private Path safePath(String key) {
        Path target = root.resolve(key).normalize();
        if (!target.startsWith(root)) throw new IllegalArgumentException("Invalid storage key");
        return target;
    }
}
