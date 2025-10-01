package com.kithya.todoapp.domain.service;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface FileStorageService {
    Mono<String> storeFile(FilePart filePart, String directory);
    Mono<Boolean> deleteFile(String filePath);
    String getFileUrl(String filePath);
    Mono<Boolean> fileExists(String filePath);
}
