package com.kithya.todoapp.infrastructure.storage;

import com.kithya.todoapp.domain.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    @Value("${app.file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.file.base-url:http://localhost:8080/files}")
    private String baseUrl;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    @Override
    public Mono<String> storeFile(FilePart filePart, String directory) {
        return Mono.fromCallable(() -> {
            validateFile(filePart);

            String dateFolder = LocalDateTime.now().format(DATE_FORMATTER);
            Path directoryPath = Paths.get(uploadDir, directory, dateFolder);
            createDirectoryIfNotExists(directoryPath);

            String originalFilename = filePart.filename();
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            Path filePath = directoryPath.resolve(uniqueFilename);
            String relativePath = Paths.get(directory, dateFolder, uniqueFilename).toString();

            return new FileUploadInfo(filePath, relativePath);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .flatMap(fileInfo ->
            DataBufferUtils.write(filePart.content(), fileInfo.filePath(), StandardOpenOption.CREATE)
                .then(Mono.just(fileInfo.relativePath()))
                .doOnSuccess(path -> log.info("File stored successfully: {}", path))
        )
        .onErrorMap(Exception.class, ex -> {
            log.error("Error storing file: {}", ex.getMessage(), ex);
            return new RuntimeException("Failed to store file: " + ex.getMessage());
        });
    }

    @Override
    public Mono<Boolean> deleteFile(String filePath) {
        return Mono.fromCallable(() -> {
            if (filePath == null || filePath.trim().isEmpty()) {
                return false;
            }

            try {
                Path path = Paths.get(uploadDir, filePath);
                boolean deleted = Files.deleteIfExists(path);
                if (deleted) {
                    log.info("File deleted successfully: {}", filePath);
                } else {
                    log.warn("File not found for deletion: {}", filePath);
                }
                return deleted;
            } catch (IOException e) {
                log.error("Error deleting file: {}", filePath, e);
                return false;
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String getFileUrl(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return null;
        }
        return baseUrl + "/" + filePath.replace("\\", "/");
    }

    @Override
    public Mono<Boolean> fileExists(String filePath) {
        return Mono.fromCallable(() -> {
            if (filePath == null || filePath.trim().isEmpty()) {
                return false;
            }
            Path path = Paths.get(uploadDir, filePath);
            return Files.exists(path);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private void validateFile(FilePart filePart) {
        String filename = filePart.filename();
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be empty");
        }

        String extension = getFileExtension(filename).toLowerCase();
        if (!isValidImageExtension(extension)) {
            throw new IllegalArgumentException("Invalid file type. Only JPG, JPEG, PNG, GIF files are allowed");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private boolean isValidImageExtension(String extension) {
        return extension.equals(".jpg") || extension.equals(".jpeg") ||
               extension.equals(".png") || extension.equals(".gif");
    }

    private void createDirectoryIfNotExists(Path directoryPath) {
        try {
            Files.createDirectories(directoryPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create directory: " + directoryPath, e);
        }
    }

    private record FileUploadInfo(Path filePath, String relativePath) {}
}
