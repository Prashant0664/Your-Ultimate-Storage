package com.project.storage_node_service.Controller;

import com.project.storage_node_service.Service.HashService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

@RestController
@RequestMapping("/api/v1/storage")
@RequiredArgsConstructor
@Slf4j
public class StorageController {

    private final HashService hashService;

    @Value("${storage.path}")
    private String storagePath;

    @PostConstruct
    public void init() throws Exception {
        Files.createDirectories(Paths.get(storagePath));
    }

    @PostMapping("/chunks/{chunkId}")
    public ResponseEntity<String> uploadChunk(
            @PathVariable String chunkId,
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-Checksum") String providedChecksum) {

        try {
            byte[] bytes = file.getBytes();

            // 1. Verify Integrity
            String actualChecksum = hashService.calculateSHA256(bytes);
            log.info(actualChecksum);
            if (!actualChecksum.equalsIgnoreCase(providedChecksum)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Checksum mismatch. Data corrupted during transit.");
            }

            // 2. Save to Disk
            Path path = Paths.get(storagePath, chunkId + ".bin");
            Files.write(path, bytes);

            log.info("Chunk {} saved successfully on node", chunkId);
            return ResponseEntity.ok("Chunk saved successfully");

        } catch (Exception e) {
            log.error("Error saving chunk: {}", chunkId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    @GetMapping("/chunks/{chunkId}")
    public ResponseEntity<Resource> downloadChunk(@PathVariable String chunkId) {
        try {
            Path path = Paths.get(storagePath, chunkId + ".bin");
            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(path);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + chunkId + ".bin\"")
                    .body(resource);
            // Spring handles the streaming efficiently from the FileSystemResource
        } catch (Exception e) {
            log.error("Download error for chunk {}: {}", chunkId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping("/chunks")
    public ResponseEntity<List<String>> listChunks() throws IOException {
        try (Stream<Path> stream = Files.list(Paths.get(storagePath))) {
            List<String> chunkIds = stream
                    .map(path -> path.getFileName().toString().replace(".bin", ""))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(chunkIds);
        }
    }

    @DeleteMapping("/chunks/{chunkId}")
    public ResponseEntity<Void> deleteChunk(@PathVariable String chunkId) {
        try {
            Path path = Paths.get(storagePath, chunkId + ".bin");
            Files.deleteIfExists(path);
            log.info("Garbage Collector: Deleted orphan chunk {}", chunkId);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @GetMapping("/chunks/{chunkId}/integrity")
    public ResponseEntity<String> getChunkIntegrity(@PathVariable String chunkId) {
        try {
            Path path = Paths.get(storagePath, chunkId + ".bin");
            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            // Physically read the file and calculate the hash NOW
            byte[] data = Files.readAllBytes(path);
            String currentHash = hashService.calculateSHA256(data);

            return ResponseEntity.ok(currentHash);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}