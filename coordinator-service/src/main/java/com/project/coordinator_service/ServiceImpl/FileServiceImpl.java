package com.project.coordinator_service.ServiceImpl;

import com.project.coordinator_service.Client.StorageNodeClient;
import com.project.coordinator_service.Config.RabbitMQConfig;
import com.project.coordinator_service.ConfigDebugger;
import com.project.coordinator_service.Converter.FileMetadataConverter;
import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.DTO.PageResponse;
import com.project.coordinator_service.Entity.ChunkRegistry;
import com.project.coordinator_service.Entity.FileLike;
import com.project.coordinator_service.Entity.FileMap;
import com.project.coordinator_service.Entity.FileMetadata;
import com.project.coordinator_service.JpaService.FileMetadataJpaService;
import com.project.coordinator_service.Repository.MONGODB.ChunkRegistryRepository;
import com.project.coordinator_service.Repository.MONGODB.FileMapRepository;
import com.project.coordinator_service.Repository.MYSQL.FileLikeRepository;
import com.project.coordinator_service.Repository.MYSQL.FileMetadataRepository;
import com.project.coordinator_service.Service.FileService;
import com.project.coordinator_service.Service.HashService;
import com.project.coordinator_service.Strategy.PlacementStrategy;
import com.project.coordinator_service.Util.TagValidator;
import com.project.shared.dto.FileTagUpdateEvent;
import com.project.shared.dto.FileUploadEvent;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {

  @Autowired
  ConfigDebugger configDebugger;

  private final FileMetadataRepository mysqlRepo;
  private final FileLikeRepository fileLikeRepo;
  private final FileMapRepository mongoRepo;
  private final ChunkRegistryRepository chunkRegistryRepo;
  private final StorageNodeClient storageClient;
  private final PlacementStrategy placementStrategy;
  private final HashService hashService;
  private final RabbitTemplate rabbitTemplate;
  private final DiscoveryClient discoveryClient;
  private final FileMetadataJpaService fileMetadataJpaService;

  private static final int CHUNK_SIZE = 5 * 1024 * 1024; // 5MB
  private static final int REPLICATION_FACTOR = 2;

  @Value("${spring.data.mongodb.uri}")
  private String mongoUri;

  @Value("${spring.datasource.url}")
  private String mysqlUrl;

  @Override
  @Transactional
  public String uploadFile(MultipartFile file, String ownerEmail, boolean isPublic, List<String> tags, String fileName) throws Exception {
    log.info("UPLOADING FILE874897");
    String fileId = UUID.randomUUID().toString();

    // Use custom fileName if provided, otherwise use original filename
    String finalFileName = (fileName != null && !fileName.trim().isEmpty())
        ? fileName.trim()
        : file.getOriginalFilename();

    log.info("Starting upload for file: {} with ID: {} by user: {}", finalFileName, fileId, ownerEmail);

    // Validate and normalize tags
    List<String> validatedTags = TagValidator.validateAndNormalize(tags);
    String tagsJson = FileMetadataConverter.tagsToJson(validatedTags);
    log.info("File {} has {} tags: {}", fileId, validatedTags.size(), validatedTags);

    // 1. Create PENDING record in MySQL
    FileMetadata metadata = FileMetadata.builder()
        .fileId(fileId)
        .fileName(finalFileName)
        .totalSize(file.getSize())
        .contentType(file.getContentType())
        .ownerEmail(ownerEmail)
        .isPublic(isPublic)
        .tags(tagsJson)
        .status(FileMetadata.UploadStatus.PENDING)
        .createdAt(LocalDateTime.now())
        .build();
    mysqlRepo.save(metadata);
    log.info("SAVED IN MYSQL");

    List<FileMap.ChunkInfo> chunkList = new ArrayList<>();
    configDebugger.debugConfigs2();
    // 2. Stream and Chunk
    try (InputStream inputStream = file.getInputStream()) {
      byte[] buffer = new byte[CHUNK_SIZE];
      int bytesRead;
      int chunkIndex = 0;

      while ((bytesRead = inputStream.read(buffer)) != -1) {
        // Handle the last chunk which might be smaller than buffer size
        byte[] chunkData = (bytesRead == CHUNK_SIZE) ? buffer : Arrays.copyOf(buffer, bytesRead);

        // Calculate Checksum for integrity (Content-Addressable Storage key)
        String chunkHash = hashService.calculateSHA256(chunkData);

        // DEDUPLICATION CHECK: Check if this chunk already exists in ChunkRegistry
        Optional<ChunkRegistry> existingChunk = chunkRegistryRepo.findById(chunkHash);
        List<String> storedNodeIds;

        if (existingChunk.isPresent()) {
          // Chunk already exists - reuse existing storage locations
          ChunkRegistry registry = existingChunk.get();
          storedNodeIds = registry.getNodeIds();
          registry.addReference(fileId); // Add this file as a reference
          chunkRegistryRepo.save(registry);
          log.info("DEDUP: Chunk {} already exists on nodes {}, added reference for file {}",
              chunkHash, storedNodeIds, fileId);
        } else {
          // New chunk - upload to storage nodes
          storedNodeIds = new ArrayList<>();

          // 3. Placement Strategy: Get best nodes based on free space
          List<ServiceInstance> targetNodes = placementStrategy.getBestNodes(REPLICATION_FACTOR);

          // 4. Upload to Target Nodes
          CustomMultipartFile customMultipartFile = new CustomMultipartFile(chunkData, chunkHash);
          for (ServiceInstance node : targetNodes) {
            try {
              storageClient.uploadChunk(node.getUri(), chunkHash, customMultipartFile, chunkHash);
              storedNodeIds.add(node.getMetadata().get("nodeId"));
            } catch (Exception e) {
              log.error("Failed to upload chunk {} to node {}", chunkHash, node.getUri(), e);
              // In a real system, you'd implement a retry or pick a new node here
            }
          }

          // Register new chunk in ChunkRegistry
          ChunkRegistry newRegistry = ChunkRegistry.builder()
              .chunkId(chunkHash)
              .nodeIds(storedNodeIds)
              .createdAt(LocalDateTime.now())
              .lastAccessedAt(LocalDateTime.now())
              .build();
          newRegistry.addReference(fileId);
          chunkRegistryRepo.save(newRegistry);
          log.info("NEW: Chunk {} uploaded to nodes {} and registered for file {}",
              chunkHash, storedNodeIds, fileId);
        }

        chunkList.add(new FileMap.ChunkInfo(chunkIndex++, chunkHash, storedNodeIds));
      }
    }

    log.info("POST screening, saving in mongo");
    log.info("step 1" + mongoUri);
    log.info("step 1" + mysqlUrl);
    // 5. Save Chunk Map to MongoDB
    try {
      FileMap fileMap = FileMap.builder()
          .fileId(fileId)
          .chunks(chunkList)
          .build();
      mongoRepo.save(fileMap);
    } catch (Exception e) {
      e.printStackTrace();
      throw new RuntimeException(e);
    }
    log.info("SAVED in mongo");
    // 6. Update MySQL to ACTIVE
    metadata.setStatus(FileMetadata.UploadStatus.ACTIVE);
    mysqlRepo.save(metadata);

    log.info("File {} successfully uploaded and distributed", fileId);

    // 7. Trigger Asynchronous Search Indexing via RabbitMQ (legacy)
    try {
      rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, metadata);
      log.info("Sent search indexing event to legacy exchange for file: {}", fileId);
    } catch (Exception e) {
      log.error("Failed to send search indexing event for file: {}", fileId, e);
      // Non-critical, continue with other events
    }

    // 8. Publish FileUploadEvent to file.events.exchange (for snapshot-service)
    FileUploadEvent event = FileUploadEvent.builder()
        .fileId(metadata.getFileId())
        .fileName(metadata.getFileName())
        .size(metadata.getTotalSize())
        .contentType(metadata.getContentType())
        .uploadTimestamp(metadata.getCreatedAt().toString())
        .ownerEmail(metadata.getOwnerEmail())
        .isPublic(metadata.isPublic())
        .tags(validatedTags)
        .build();

    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.FILE_EVENTS_EXCHANGE,
          RabbitMQConfig.FILE_UPLOAD_ROUTING_KEY,
          event
      );
      log.info("Sent FileUploadEvent to file.events.exchange for file: {}", fileId);
    } catch (Exception e) {
      log.error("Failed to send FileUploadEvent for file: {}", fileId, e);
      // Non-critical, thumbnail will not be generated but file upload succeeds
    }

    return fileId;
  }

  @Override
  public void downloadFile(String fileId, String currentUserEmail, HttpServletResponse response) throws Exception {
    // 1. Get Metadata for original filename
    FileMetadata metadata = mysqlRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("File not found in MySQL"));

    // AUTHORIZATION CHECK
    // If file is private, only the owner can download
    if (!metadata.isPublic() && !metadata.getOwnerEmail().equals(currentUserEmail)) {
      log.warn("User {} attempted to access private file {} owned by {}",
          currentUserEmail, fileId, metadata.getOwnerEmail());
      throw new SecurityException("You do not have permission to access this private file");
    }

    // INCREMENT VIEW COUNT - User has permission to download
    metadata.setViewCount(metadata.getViewCount() == null ? 1L : metadata.getViewCount() + 1);
    mysqlRepo.save(metadata);
    log.info("View count incremented for file {}: now {}", fileId, metadata.getViewCount());

    // 2. Get Chunk Map from MongoDB
    FileMap fileMap = mongoRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("Chunk map not found in MongoDB"));

    // 3. Set Response Headers
    response.setContentType(metadata.getContentType());
    response.setHeader("Content-Disposition", "attachment; filename=\"" + metadata.getFileName() + "\"");
    response.setContentLengthLong(metadata.getTotalSize());

    // 4. Iterate and Stitch Chunks
    for (FileMap.ChunkInfo chunk : fileMap.getChunks()) {
      // Simple Logic: Try the first node in the list
      // Advanced: You could query Eureka here to see which node is healthiest
      String targetNodeId = chunk.getNodeIds().get(0);

      // Find the URI of the node from Eureka
      URI nodeUri = null;

      for (String nodeId : chunk.getNodeIds()) {
        nodeUri = discoveryClient.getInstances("storage-node-service").stream()
            .filter(inst -> nodeId.equals(inst.getMetadata().get("nodeId")))
            .findFirst()
            .map(ServiceInstance::getUri)
            .orElse(null);

        if (nodeUri != null) break; // Found a healthy node, stop looking
      }

      if (nodeUri == null) {
        throw new RuntimeException("All replica nodes for chunk " + chunk.getChunkId() + " are offline!");
      }
      log.info("Fetching chunk {} from {}", chunk.getChunkId(), targetNodeId);
      byte[] chunkBytes = storageClient.downloadChunk(nodeUri, chunk.getChunkId());

      response.getOutputStream().write(chunkBytes);
      response.getOutputStream().flush(); // Push the chunk to the user immediately
    }
  }

  // ============ TAG MANAGEMENT ============

  @Override
  @Transactional
  public void updateFileTags(String fileId, String currentUserEmail, List<String> tags) throws Exception {
    FileMetadata metadata = mysqlRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("File not found"));

    // Only the owner can update tags
    if (!metadata.getOwnerEmail().equals(currentUserEmail)) {
      throw new SecurityException("Only the file owner can update tags");
    }

    // Validate and normalize tags
    List<String> validatedTags = TagValidator.validateAndNormalize(tags);
    String tagsJson = FileMetadataConverter.tagsToJson(validatedTags);

    metadata.setTags(tagsJson);
    mysqlRepo.save(metadata);

    log.info("Tags updated for file {} by {}: {}", fileId, currentUserEmail, validatedTags);

    // Publish tag update event to RabbitMQ for search service sync
    FileTagUpdateEvent event = FileTagUpdateEvent.builder()
        .fileId(fileId)
        .tags(validatedTags)
        .build();

    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.FILE_EVENTS_EXCHANGE,
          RabbitMQConfig.FILE_TAG_UPDATE_ROUTING_KEY,
          event
      );
      log.info("Published tag update event for file {}: {}", fileId, validatedTags);
    } catch (Exception e) {
      log.error("Failed to publish tag update event for file {}", fileId, e);
      // Non-critical: MySQL is the source of truth, search index will be stale but upload succeeds
    }
  }

  @Override
  public List<String> getFileTags(String fileId) {
    FileMetadata metadata = mysqlRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("File not found"));

    return FileMetadataConverter.parseTags(metadata.getTags());
  }

  @Override
  public List<FileMetadataDto> listPublicFiles() {
    return enrichWithLikeData(fileMetadataJpaService.findActivePublicFiles(), null);
  }

  @Override
  public List<FileMetadataDto> listPublicFiles(String currentUserEmail) {
    log.info("fincor");
    return enrichWithLikeData(fileMetadataJpaService.findActivePublicFiles(), currentUserEmail);
  }

  @Override
  public List<FileMetadataDto> listMyFiles(String ownerEmail) {
    return enrichWithLikeData(fileMetadataJpaService.findByOwnerEmail(ownerEmail), ownerEmail);
  }

  /**
   * Enrich DTOs with like count and likedByCurrentUser flag.
   */
  private List<FileMetadataDto> enrichWithLikeData(List<FileMetadataDto> files, String currentUserEmail) {
    for (FileMetadataDto dto : files) {
      dto.setLikeCount(fileLikeRepo.countByFileId(dto.getFileId()));
      if (currentUserEmail != null) {
        dto.setLikedByCurrentUser(fileLikeRepo.existsByFileIdAndUserEmail(dto.getFileId(), currentUserEmail));
      } else {
        dto.setLikedByCurrentUser(false);
      }
    }
    return files;
  }

  @Override
  public void updateFileVisibility(String fileId, String currentUserEmail, boolean isPublic) throws Exception {
    FileMetadata metadata = mysqlRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("File not found"));

    // Only the owner can change visibility
    if (!metadata.getOwnerEmail().equals(currentUserEmail)) {
      throw new SecurityException("Only the file owner can change visibility settings");
    }

    fileMetadataJpaService.updateVisibility(fileId, isPublic);
    log.info("File {} visibility updated to {} by {}", fileId, isPublic ? "public" : "private", currentUserEmail);
  }

  @Override
  public void deleteFile(String fileId, String currentUserEmail) throws Exception {
    FileMetadata metadata = mysqlRepo.findById(fileId)
        .orElseThrow(() -> new RuntimeException("File not found"));

    // Only the owner can delete the file
    if (!metadata.getOwnerEmail().equals(currentUserEmail)) {
      throw new SecurityException("Only the file owner can delete this file");
    }

    // Remove chunk references from ChunkRegistry
    Optional<FileMap> fileMapOpt = mongoRepo.findById(fileId);
    if (fileMapOpt.isPresent()) {
      FileMap fileMap = fileMapOpt.get();
      for (FileMap.ChunkInfo chunk : fileMap.getChunks()) {
        Optional<ChunkRegistry> registryOpt = chunkRegistryRepo.findById(chunk.getChunkId());
        if (registryOpt.isPresent()) {
          ChunkRegistry registry = registryOpt.get();
          registry.removeReference(fileId);
          chunkRegistryRepo.save(registry);
          log.info("Removed reference for file {} from chunk {}, remaining refs: {}",
              fileId, chunk.getChunkId(), registry.getReferenceCount());
        }
      }
    }

    // Mark as deleted (soft delete)
    fileMetadataJpaService.updateStatus(fileId, FileMetadata.UploadStatus.DELETED);
    log.info("File {} deleted by owner {}", fileId, currentUserEmail);
  }

  @Override
  @Transactional
  public boolean likeFile(String fileId, String userEmail) {
    // Check if file exists
    if (!mysqlRepo.existsById(fileId)) {
      throw new RuntimeException("File not found");
    }

    // Check if already liked
    if (fileLikeRepo.existsByFileIdAndUserEmail(fileId, userEmail)) {
      log.info("User {} has already liked file {}", userEmail, fileId);
      return false;
    }

    // Create the like
    FileLike like = FileLike.builder()
        .fileId(fileId)
        .userEmail(userEmail)
        .likedAt(LocalDateTime.now())
        .build();
    fileLikeRepo.save(like);
    log.info("User {} liked file {}", userEmail, fileId);
    return true;
  }

  @Override
  @Transactional
  public boolean unlikeFile(String fileId, String userEmail) {
    // Check if file exists
    if (!mysqlRepo.existsById(fileId)) {
      throw new RuntimeException("File not found");
    }

    // Check if liked
    Optional<FileLike> likeOpt = fileLikeRepo.findByFileIdAndUserEmail(fileId, userEmail);
    if (likeOpt.isEmpty()) {
      log.info("User {} has not liked file {}", userEmail, fileId);
      return false;
    }

    // Remove the like
    fileLikeRepo.delete(likeOpt.get());
    log.info("User {} unliked file {}", userEmail, fileId);
    return true;
  }

  @Override
  public boolean isLikedByUser(String fileId, String userEmail) {
    return fileLikeRepo.existsByFileIdAndUserEmail(fileId, userEmail);
  }

  @Override
  public long getLikeCount(String fileId) {
    return fileLikeRepo.countByFileId(fileId);
  }

  @Override
  public List<FileMetadataDto> getLikedFiles(String userEmail) {
    List<FileLike> likes = fileLikeRepo.findByUserEmail(userEmail);
    List<FileMetadataDto> likedFiles = new ArrayList<>();

    for (FileLike like : likes) {
      Optional<FileMetadata> metadataOpt = mysqlRepo.findById(like.getFileId());
      if (metadataOpt.isPresent() && metadataOpt.get().getStatus() == FileMetadata.UploadStatus.ACTIVE) {
        FileMetadata metadata = metadataOpt.get();
        FileMetadataDto dto = FileMetadataDto.builder()
            .fileId(metadata.getFileId())
            .fileName(metadata.getFileName())
            .totalSize(metadata.getTotalSize())
            .contentType(metadata.getContentType())
            .ownerEmail(metadata.getOwnerEmail())
            .isPublic(metadata.isPublic())
            .status(metadata.getStatus())
            .viewCount(metadata.getViewCount())
            .likeCount(fileLikeRepo.countByFileId(metadata.getFileId()))
            .likedByCurrentUser(true) // By definition, this user liked it
            .thumbnailId(metadata.getThumbnailId())
            .thumbnailUrl(metadata.getThumbnailId() != null
                ? "/api/v1/files/thumbnail/" + metadata.getFileId() : null)
            .build();
        likedFiles.add(dto);
      }
    }
    return likedFiles;
  }

  // ============ PAGINATED METHODS ============

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> listPublicFilesPaginated(int page, int size, String currentUserEmail) {
    log.info("Listing public files - page: {}, size: {}", page, size);

    Pageable pageable = PageRequest.of(page, size);
    Page<FileMetadata> filePage = mysqlRepo.findByIsPublicTrueAndStatusOrderByCreatedAtDesc(
        FileMetadata.UploadStatus.ACTIVE, pageable);

    List<FileMetadataDto> dtos = filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList();

    // Enrich with like data
    enrichWithLikeData(dtos, currentUserEmail);

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> listMyFilesPaginated(String ownerEmail, int page, int size) {
    log.info("Listing files for user: {} - page: {}, size: {}", ownerEmail, page, size);

    Pageable pageable = PageRequest.of(page, size);
    Page<FileMetadata> filePage = mysqlRepo.findByOwnerEmailAndStatusNotOrderByCreatedAtDesc(
        ownerEmail, FileMetadata.UploadStatus.DELETED, pageable);

    List<FileMetadataDto> dtos = filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList();

    // Enrich with like data
    enrichWithLikeData(dtos, ownerEmail);

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> searchPublicFiles(String search, int page, int size, String currentUserEmail) {
    log.info("Searching public files for '{}' - page: {}, size: {}", search, page, size);

    Pageable pageable = PageRequest.of(page, size);
    Page<FileMetadata> filePage = mysqlRepo.searchPublicFilesByFileName(
        FileMetadata.UploadStatus.ACTIVE, search, pageable);

    List<FileMetadataDto> dtos = filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList();

    // Enrich with like data
    enrichWithLikeData(dtos, currentUserEmail);

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> searchMyFiles(String ownerEmail, String search, int page, int size) {
    log.info("Searching files for user: {} with query '{}' - page: {}, size: {}", ownerEmail, search, page, size);

    Pageable pageable = PageRequest.of(page, size);
    Page<FileMetadata> filePage = mysqlRepo.searchUserFilesByFileName(
        ownerEmail, FileMetadata.UploadStatus.DELETED, search, pageable);

    List<FileMetadataDto> dtos = filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList();

    // Enrich with like data
    enrichWithLikeData(dtos, ownerEmail);

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> getLikedFilesPaginated(String userEmail, int page, int size) {
    log.info("Listing liked files for user: {} - page: {}, size: {}", userEmail, page, size);

    // Get all liked file IDs for this user
    List<FileLike> allLikes = fileLikeRepo.findByUserEmail(userEmail);

    // Filter to only active files and apply pagination manually
    List<FileMetadataDto> allLikedFiles = new ArrayList<>();
    for (FileLike like : allLikes) {
      Optional<FileMetadata> metadataOpt = mysqlRepo.findById(like.getFileId());
      if (metadataOpt.isPresent() && metadataOpt.get().getStatus() == FileMetadata.UploadStatus.ACTIVE) {
        FileMetadata metadata = metadataOpt.get();
        FileMetadataDto dto = FileMetadataConverter.toDto(metadata);
        if (dto != null) {
          dto.setLikeCount(fileLikeRepo.countByFileId(metadata.getFileId()));
          dto.setLikedByCurrentUser(true);
        }
        allLikedFiles.add(dto);
      }
    }

    // Apply pagination
    int totalElements = allLikedFiles.size();
    int fromIndex = page * size;
    int toIndex = Math.min(fromIndex + size, totalElements);

    List<FileMetadataDto> pageContent = fromIndex < totalElements
        ? allLikedFiles.subList(fromIndex, toIndex)
        : new ArrayList<>();

    return PageResponse.of(pageContent, page, size, totalElements);
  }

  // ============ FILTERED & SORTED METHODS ============

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> listPublicFilesFiltered(int page, int size, String currentUserEmail,
                                                                String fileType, String sortBy, String search, String searchType) {
    log.info("Listing public files with filters - page: {}, size: {}, fileType: {}, sortBy: {}, search: {}, searchType: {}",
        page, size, fileType, sortBy, search, searchType);

    Sort sort = getSortFromSortBy(sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);
    // For tag search, we don't need sort in pageable since native queries have explicit ORDER BY
    Pageable pageableNoSort = PageRequest.of(page, size);
    String contentTypePattern = getContentTypePattern(fileType);

    Page<FileMetadata> filePage;

    boolean hasSearch = search != null && !search.trim().isEmpty();
    boolean hasTypeFilter = contentTypePattern != null;
    boolean isTagSearch = "tag".equalsIgnoreCase(searchType);

    if (hasSearch && hasTypeFilter) {
      if (isTagSearch) {
        filePage = searchPublicFilesByTagWithContentTypeAndSort(
            search.trim().toLowerCase(), contentTypePattern, sortBy, pageableNoSort);
      } else {
        filePage = mysqlRepo.searchPublicFilesByContentTypeWithSort(
            FileMetadata.UploadStatus.ACTIVE, search.trim(), contentTypePattern, pageable);
      }
    } else if (hasSearch) {
      if (isTagSearch) {
        filePage = searchPublicFilesByTagWithSort(search.trim().toLowerCase(), sortBy, pageableNoSort);
      } else {
        filePage = mysqlRepo.searchPublicFilesWithSort(
            FileMetadata.UploadStatus.ACTIVE, search.trim(), pageable);
      }
    } else if (hasTypeFilter) {
      filePage = mysqlRepo.findPublicFilesByContentTypeWithSort(
          FileMetadata.UploadStatus.ACTIVE, contentTypePattern, pageable);
    } else {
      filePage = mysqlRepo.findPublicFilesWithSort(
          FileMetadata.UploadStatus.ACTIVE, pageable);
    }

    List<FileMetadataDto> dtos = new ArrayList<>(filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList());

    enrichWithLikeData(dtos, currentUserEmail);

    // Handle most_liked sorting in memory after enriching with like counts
    if (requiresLikeSorting(sortBy)) {
      dtos.sort((a, b) -> Long.compare(b.getLikeCount(), a.getLikeCount()));
    }

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  @Override
  @Transactional(readOnly = true)
  public PageResponse<FileMetadataDto> listMyFilesFiltered(String ownerEmail, int page, int size,
                                                            String fileType, String sortBy, String search, String searchType) {
    log.info("Listing user files with filters - owner: {}, page: {}, size: {}, fileType: {}, sortBy: {}, search: {}, searchType: {}",
        ownerEmail, page, size, fileType, sortBy, search, searchType);

    Sort sort = getSortFromSortBy(sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);
    // For tag search, we don't need sort in pageable since native queries have explicit ORDER BY
    Pageable pageableNoSort = PageRequest.of(page, size);
    String contentTypePattern = getContentTypePattern(fileType);

    Page<FileMetadata> filePage;

    boolean hasSearch = search != null && !search.trim().isEmpty();
    boolean hasTypeFilter = contentTypePattern != null;
    boolean isTagSearch = "tag".equalsIgnoreCase(searchType);

    if (hasSearch && hasTypeFilter) {
      if (isTagSearch) {
        filePage = searchUserFilesByTagWithContentTypeAndSort(
            ownerEmail, search.trim().toLowerCase(), contentTypePattern, sortBy, pageableNoSort);
      } else {
        filePage = mysqlRepo.searchUserFilesByContentTypeWithSort(
            ownerEmail, FileMetadata.UploadStatus.DELETED, search.trim(), contentTypePattern, pageable);
      }
    } else if (hasSearch) {
      if (isTagSearch) {
        filePage = searchUserFilesByTagWithSort(ownerEmail, search.trim().toLowerCase(), sortBy, pageableNoSort);
      } else {
        filePage = mysqlRepo.searchUserFilesWithSort(
            ownerEmail, FileMetadata.UploadStatus.DELETED, search.trim(), pageable);
      }
    } else if (hasTypeFilter) {
      filePage = mysqlRepo.findUserFilesByContentTypeWithSort(
          ownerEmail, FileMetadata.UploadStatus.DELETED, contentTypePattern, pageable);
    } else {
      filePage = mysqlRepo.findUserFilesWithSort(
          ownerEmail, FileMetadata.UploadStatus.DELETED, pageable);
    }

    List<FileMetadataDto> dtos = new ArrayList<>(filePage.getContent().stream()
        .map(FileMetadataConverter::toDto)
        .toList());

    enrichWithLikeData(dtos, ownerEmail);

    // Handle most_liked sorting in memory after enriching with like counts
    if (requiresLikeSorting(sortBy)) {
      dtos.sort((a, b) -> Long.compare(b.getLikeCount(), a.getLikeCount()));
    }

    return PageResponse.of(dtos, page, size, filePage.getTotalElements());
  }

  /**
   * Convert fileType filter to SQL LIKE pattern for contentType.
   * Returns null for "all" or unknown types (no filter).
   */
  private String getContentTypePattern(String fileType) {
    if (fileType == null || fileType.isEmpty() || "all".equalsIgnoreCase(fileType)) {
      return null;
    }

    return switch (fileType.toLowerCase()) {
      case "image" -> "image/%";
      case "video" -> "video/%";
      case "audio" -> "audio/%";
      case "document" -> "application/pdf%"; // Extend as needed for other document types
      case "archive" -> "application/zip%";  // Extend as needed for other archive types
      default -> null;
    };
  }

  /**
   * Convert sortBy string to Spring Data Sort object.
   * Note: 'most_liked' requires special handling since likeCount is not a DB column.
   */
  private Sort getSortFromSortBy(String sortBy) {
    if (sortBy == null || sortBy.isEmpty()) {
      return Sort.by(Sort.Direction.DESC, "createdAt"); // Default: newest first
    }

    return switch (sortBy.toLowerCase()) {
      case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
      case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
      case "name_asc" -> Sort.by(Sort.Direction.ASC, "fileName");
      case "name_desc" -> Sort.by(Sort.Direction.DESC, "fileName");
      case "size_asc" -> Sort.by(Sort.Direction.ASC, "totalSize");
      case "size_desc" -> Sort.by(Sort.Direction.DESC, "totalSize");
      case "most_viewed" -> Sort.by(Sort.Direction.DESC, "viewCount");
      // most_liked needs special handling - likeCount is calculated, not stored
      // For now, we'll fetch and sort in memory for this case
      case "most_liked" -> Sort.by(Sort.Direction.DESC, "createdAt");
      default -> Sort.by(Sort.Direction.DESC, "createdAt");
    };
  }

  /**
   * Check if sorting by likes requires in-memory sorting.
   */
  private boolean requiresLikeSorting(String sortBy) {
    return "most_liked".equalsIgnoreCase(sortBy);
  }

  // ============ TAG SEARCH HELPER METHODS ============
  // These methods select the appropriate native query based on sortBy parameter

  /**
   * Search public files by tag with the appropriate sort order.
   */
  private Page<FileMetadata> searchPublicFilesByTagWithSort(String tag, String sortBy, Pageable pageable) {
    FileMetadata.UploadStatus activeStatus = FileMetadata.UploadStatus.ACTIVE;
    String normalizedSort = sortBy != null ? sortBy.toLowerCase() : "newest";

    return switch (normalizedSort) {
      case "oldest" -> mysqlRepo.searchPublicFilesByTagOldest(activeStatus, tag, pageable);
      case "name_asc" -> mysqlRepo.searchPublicFilesByTagNameAsc(activeStatus, tag, pageable);
      case "name_desc" -> mysqlRepo.searchPublicFilesByTagNameDesc(activeStatus, tag, pageable);
      case "size_asc" -> mysqlRepo.searchPublicFilesByTagSizeAsc(activeStatus, tag, pageable);
      case "size_desc" -> mysqlRepo.searchPublicFilesByTagSizeDesc(activeStatus, tag, pageable);
      case "most_liked" -> mysqlRepo.searchPublicFilesByTagMostLiked(activeStatus, tag, pageable);
      case "most_viewed" -> mysqlRepo.searchPublicFilesByTagMostViewed(activeStatus, tag, pageable);
      default -> mysqlRepo.searchPublicFilesByTagNewest(activeStatus, tag, pageable); // "newest" or any other value
    };
  }

  /**
   * Search public files by tag with content type filter and the appropriate sort order.
   */
  private Page<FileMetadata> searchPublicFilesByTagWithContentTypeAndSort(String tag, String contentTypePattern,
                                                                           String sortBy, Pageable pageable) {
    FileMetadata.UploadStatus activeStatus = FileMetadata.UploadStatus.ACTIVE;
    String normalizedSort = sortBy != null ? sortBy.toLowerCase() : "newest";

    return switch (normalizedSort) {
      case "oldest" -> mysqlRepo.searchPublicFilesByTagAndContentTypeOldest(activeStatus, tag, contentTypePattern, pageable);
      case "name_asc" -> mysqlRepo.searchPublicFilesByTagAndContentTypeNameAsc(activeStatus, tag, contentTypePattern, pageable);
      case "name_desc" -> mysqlRepo.searchPublicFilesByTagAndContentTypeNameDesc(activeStatus, tag, contentTypePattern, pageable);
      case "size_asc" -> mysqlRepo.searchPublicFilesByTagAndContentTypeSizeAsc(activeStatus, tag, contentTypePattern, pageable);
      case "size_desc" -> mysqlRepo.searchPublicFilesByTagAndContentTypeSizeDesc(activeStatus, tag, contentTypePattern, pageable);
      case "most_liked" -> mysqlRepo.searchPublicFilesByTagAndContentTypeMostLiked(activeStatus, tag, contentTypePattern, pageable);
      case "most_viewed" -> mysqlRepo.searchPublicFilesByTagAndContentTypeMostViewed(activeStatus, tag, contentTypePattern, pageable);
      default -> mysqlRepo.searchPublicFilesByTagAndContentTypeNewest(activeStatus, tag, contentTypePattern, pageable);
    };
  }

  /**
   * Search user files by tag with the appropriate sort order.
   */
  private Page<FileMetadata> searchUserFilesByTagWithSort(String ownerEmail, String tag, String sortBy, Pageable pageable) {
    FileMetadata.UploadStatus excludeStatus = FileMetadata.UploadStatus.DELETED;
    String normalizedSort = sortBy != null ? sortBy.toLowerCase() : "newest";

    return switch (normalizedSort) {
      case "oldest" -> mysqlRepo.searchUserFilesByTagOldest(ownerEmail, excludeStatus, tag, pageable);
      case "name_asc" -> mysqlRepo.searchUserFilesByTagNameAsc(ownerEmail, excludeStatus, tag, pageable);
      case "name_desc" -> mysqlRepo.searchUserFilesByTagNameDesc(ownerEmail, excludeStatus, tag, pageable);
      case "size_asc" -> mysqlRepo.searchUserFilesByTagSizeAsc(ownerEmail, excludeStatus, tag, pageable);
      case "size_desc" -> mysqlRepo.searchUserFilesByTagSizeDesc(ownerEmail, excludeStatus, tag, pageable);
      case "most_liked" -> mysqlRepo.searchUserFilesByTagMostLiked(ownerEmail, excludeStatus, tag, pageable);
      case "most_viewed" -> mysqlRepo.searchUserFilesByTagMostViewed(ownerEmail, excludeStatus, tag, pageable);
      default -> mysqlRepo.searchUserFilesByTagNewest(ownerEmail, excludeStatus, tag, pageable);
    };
  }

  /**
   * Search user files by tag with content type filter and the appropriate sort order.
   */
  private Page<FileMetadata> searchUserFilesByTagWithContentTypeAndSort(String ownerEmail, String tag,
                                                                         String contentTypePattern, String sortBy,
                                                                         Pageable pageable) {
    FileMetadata.UploadStatus excludeStatus = FileMetadata.UploadStatus.DELETED;
    String normalizedSort = sortBy != null ? sortBy.toLowerCase() : "newest";

    return switch (normalizedSort) {
      case "oldest" -> mysqlRepo.searchUserFilesByTagAndContentTypeOldest(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "name_asc" -> mysqlRepo.searchUserFilesByTagAndContentTypeNameAsc(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "name_desc" -> mysqlRepo.searchUserFilesByTagAndContentTypeNameDesc(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "size_asc" -> mysqlRepo.searchUserFilesByTagAndContentTypeSizeAsc(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "size_desc" -> mysqlRepo.searchUserFilesByTagAndContentTypeSizeDesc(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "most_liked" -> mysqlRepo.searchUserFilesByTagAndContentTypeMostLiked(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      case "most_viewed" -> mysqlRepo.searchUserFilesByTagAndContentTypeMostViewed(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
      default -> mysqlRepo.searchUserFilesByTagAndContentTypeNewest(ownerEmail, excludeStatus, tag, contentTypePattern, pageable);
    };
  }
}
