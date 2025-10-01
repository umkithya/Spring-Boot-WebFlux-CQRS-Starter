package com.kithya.todoapp.presentation.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    @Value("${app.file.upload-dir:uploads}")
    private String uploadDir;

    @GetMapping("/{directory}/{year}/{month}/{day}/{filename}")
    public Mono<ResponseEntity<Resource>> serveFile(
            @PathVariable String directory,
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename) {

        return Mono.fromCallable(() -> {
            try {
                Path filePath = Paths.get(uploadDir, directory, year, month, day, filename);

                if (!Files.exists(filePath)) {
                    log.warn("File not found: {}", filePath);
                    return ResponseEntity.<Resource>notFound().build();
                }

                Resource resource = new FileSystemResource(filePath);
                String contentType = determineContentType(filename);

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, contentType)
                        .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                        .body(resource);
            } catch (Exception e) {
                log.error("Error serving file: {}/{}/{}/{}/{}", directory, year, month, day, filename, e);
                return ResponseEntity.<Resource>notFound().build();
            }
        });
    }

    private String determineContentType(String filename) {
        String extension = filename.toLowerCase();
        if (extension.endsWith(".jpg") || extension.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        } else if (extension.endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        } else if (extension.endsWith(".gif")) {
            return MediaType.IMAGE_GIF_VALUE;
        }
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}
