package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.Entity.ThumbnailMetadata;
import com.project.coordinator_service.Repository.MONGODB.ThumbnailRepository;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import com.project.coordinator_service.Service.ThumbnailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ThumbnailServiceImpl implements ThumbnailService {

    private final ThumbnailRepository thumbnailRepository;
    private final FileMetadataRepository fileMetadataRepository;

    @Override
    @Transactional
    public String storeThumbnail(String originalFileId, byte[] data, String contentType,
                                 int width, int height, String processorType) {
        log.info("Storing thumbnail for file: {}, size: {} bytes", originalFileId, data.length);

        // Generate thumbnail ID
        String thumbnailId = "thumb-" + UUID.randomUUID().toString();

        // Delete existing thumbnail if any
        if (thumbnailRepository.existsByOriginalFileId(originalFileId)) {
            log.info("Replacing existing thumbnail for file: {}", originalFileId);
            thumbnailRepository.deleteByOriginalFileId(originalFileId);
        }

        // Create thumbnail metadata
        ThumbnailMetadata thumbnail = ThumbnailMetadata.builder()
                .thumbnailId(thumbnailId)
                .originalFileId(originalFileId)
                .data(data)
                .contentType(contentType)
                .width(width)
                .height(height)
                .sizeBytes(data.length)
                .processorType(processorType)
                .createdAt(LocalDateTime.now())
                .build();

        thumbnailRepository.save(thumbnail);

        // Update file metadata with thumbnail ID
        Optional<FileMetadata> fileMetadataOpt = fileMetadataRepository.findById(originalFileId);
        if (fileMetadataOpt.isPresent()) {
            FileMetadata fileMetadata = fileMetadataOpt.get();
            fileMetadata.setThumbnailId(thumbnailId);
            fileMetadataRepository.save(fileMetadata);
            log.info("Updated file metadata with thumbnailId: {}", thumbnailId);
        } else {
            log.warn("File metadata not found for: {}", originalFileId);
        }

        log.info("Thumbnail stored successfully: {} for file: {}", thumbnailId, originalFileId);
        return thumbnailId;
    }

    @Override
    public Optional<ThumbnailMetadata> getThumbnail(String fileId) {
        Optional<ThumbnailMetadata> thumbnail = thumbnailRepository.findByOriginalFileId(fileId);

        if (thumbnail.isPresent()) {
            // Update last accessed time
            ThumbnailMetadata meta = thumbnail.get();
            meta.setLastAccessedAt(LocalDateTime.now());
            thumbnailRepository.save(meta);
        }

        return thumbnail;
    }

    @Override
    public Optional<ThumbnailMetadata> getThumbnailById(String thumbnailId) {
        return thumbnailRepository.findById(thumbnailId);
    }

    @Override
    public boolean hasThumbnail(String fileId) {
        return thumbnailRepository.existsByOriginalFileId(fileId);
    }

    @Override
    public void deleteThumbnail(String fileId) {
        log.info("Deleting thumbnail for file: {}", fileId);
        thumbnailRepository.deleteByOriginalFileId(fileId);

        // Clear thumbnail ID from file metadata
        Optional<FileMetadata> fileMetadataOpt = fileMetadataRepository.findById(fileId);
        if (fileMetadataOpt.isPresent()) {
            FileMetadata fileMetadata = fileMetadataOpt.get();
            fileMetadata.setThumbnailId(null);
            fileMetadataRepository.save(fileMetadata);
        }
    }
}
