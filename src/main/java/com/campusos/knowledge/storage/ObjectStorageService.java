package com.campusos.knowledge.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ObjectStorageService {
    String put(String key, MultipartFile file) throws IOException;
    String putText(String key, String content, String contentType) throws IOException;
}
