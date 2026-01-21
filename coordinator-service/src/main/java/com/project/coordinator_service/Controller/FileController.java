package com.project.coordinator_service.Controller;

import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.DTO.PageResponse;
import com.project.coordinator_service.Service.FileService;
import com.project.coordinator_service.Util.TagValidator;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {

  private final FileService fileService;

  /**
   * Upload a file with visibility setting and optional tags.
   * The X-User-Email header is added by the API Gateway after JWT validation.
   *
   * @param file       the file to upload
   * @param isPublic   whether the file should be public (default: false)
   * @param tags       optional list of tags (max 10, each max 20 chars)
   * @param ownerEmail user's email from gateway
   */
  @PostMapping("/upload")
  public ResponseEntity<String> upload(
      @RequestParam("file") MultipartFile file,
      @RequestParam(value = "isPublic", defaultValue = "false") boolean isPublic,
      @RequestParam(value = "tags", required = false) List<String> tags,
      @RequestParam(value = "fileName", required = false) String fileName,
      @RequestHeader("X-User-Email") String ownerEmail) {
    log.info("RECEIVED UPLOAD REQUEST from user: {} with tags: {}, fileName: {}", ownerEmail, tags, fileName);

    // Validate tags before processing
    String validationError = TagValidator.getValidationError(tags);
    if (validationError != null) {
      return ResponseEntity.badRequest().body("Invalid tags: " + validationError);
    }

    try {
      String fileId = fileService.uploadFile(file, ownerEmail, isPublic, tags, fileName);
      return ResponseEntity.ok("Upload successful. File ID: " + fileId);
    } catch (Exception e) {
      log.error("Upload failed", e);
      return ResponseEntity.internalServerError()
          .body("Upload failed: " + e.getMessage());
    }
  }

  /**
   * Download a file. Authorization is checked in the service layer.
   * Public files can be downloaded by anyone (who is logged in).
   * Private files can only be downloaded by the owner.
   */
  @GetMapping("/download/{fileId}")
  public void download(
      @PathVariable String fileId,
      @RequestHeader("X-User-Email") String currentUserEmail,
      HttpServletResponse response) {
    try {
      fileService.downloadFile(fileId, currentUserEmail, response);
    } catch (SecurityException e) {
      log.warn("Access denied for file {}: {}", fileId, e.getMessage());
      response.setStatus(HttpStatus.FORBIDDEN.value());
    } catch (Exception e) {
      log.error("Download failed for file {}", fileId, e);
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

  /**
   * List all public files. This endpoint shows files available for "Discovery".
   * No authentication required to view the list, but download requires sign-in.
   */
  @GetMapping("/public")
  public ResponseEntity<List<FileMetadataDto>> listPublicFiles(
      @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {
    try {
      List<FileMetadataDto> publicFiles = currentUserEmail != null
          ? fileService.listPublicFiles(currentUserEmail)
          : fileService.listPublicFiles();
      return ResponseEntity.ok(publicFiles);
    } catch (Exception e) {
      log.error("Failed to list public files", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * List files owned by the current user.
   */
  @GetMapping("/my-files")
  public ResponseEntity<List<FileMetadataDto>> listMyFiles(
      @RequestHeader("X-User-Email") String ownerEmail) {
    try {
      List<FileMetadataDto> myFiles = fileService.listMyFiles(ownerEmail);
      return ResponseEntity.ok(myFiles);
    } catch (Exception e) {
      log.error("Failed to list files for user {}", ownerEmail, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Update file visibility (public/private).
   * Only the file owner can change this setting.
   */
  @PatchMapping("/{fileId}/visibility")
  public ResponseEntity<String> updateVisibility(
      @PathVariable String fileId,
      @RequestParam("isPublic") boolean isPublic,
      @RequestHeader("X-User-Email") String currentUserEmail) {
    try {
      fileService.updateFileVisibility(fileId, currentUserEmail, isPublic);
      return ResponseEntity.ok("File visibility updated to " + (isPublic ? "public" : "private"));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
    } catch (Exception e) {
      log.error("Failed to update visibility for file {}", fileId, e);
      return ResponseEntity.internalServerError().body("Failed to update visibility: " + e.getMessage());
    }
  }

  /**
   * Delete a file. Only the owner can delete.
   */
  @DeleteMapping("/{fileId}")
  public ResponseEntity<String> deleteFile(
      @PathVariable String fileId,
      @RequestHeader("X-User-Email") String currentUserEmail) {
    try {
      fileService.deleteFile(fileId, currentUserEmail);
      return ResponseEntity.ok("File deleted successfully");
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
    } catch (Exception e) {
      log.error("Failed to delete file {}", fileId, e);
      return ResponseEntity.internalServerError().body("Failed to delete file: " + e.getMessage());
    }
  }

  // ============ TAG MANAGEMENT ENDPOINTS ============

  /**
   * Update tags for a file. Only the owner can update tags.
   *
   * @param fileId           the file ID
   * @param tags             new list of tags (replaces existing tags)
   * @param currentUserEmail user's email from gateway
   */
  @PatchMapping("/{fileId}/tags")
  public ResponseEntity<?> updateTags(
      @PathVariable String fileId,
      @RequestBody List<String> tags,
      @RequestHeader("X-User-Email") String currentUserEmail) {

    // Validate tags before processing
    String validationError = TagValidator.getValidationError(tags);
    if (validationError != null) {
      return ResponseEntity.badRequest().body(Map.of("error", validationError));
    }

    try {
      fileService.updateFileTags(fileId, currentUserEmail, tags);
      List<String> normalizedTags = TagValidator.validateAndNormalize(tags);
      return ResponseEntity.ok(Map.of(
          "message", "Tags updated successfully",
          "fileId", fileId,
          "tags", normalizedTags
      ));
    } catch (SecurityException e) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("Failed to update tags for file {}", fileId, e);
      return ResponseEntity.internalServerError()
          .body(Map.of("error", "Failed to update tags: " + e.getMessage()));
    }
  }

  /**
   * Get tags for a file.
   *
   * @param fileId the file ID
   */
  @GetMapping("/{fileId}/tags")
  public ResponseEntity<?> getTags(@PathVariable String fileId) {
    try {
      List<String> tags = fileService.getFileTags(fileId);
      return ResponseEntity.ok(Map.of(
          "fileId", fileId,
          "tags", tags
      ));
    } catch (RuntimeException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      log.error("Failed to get tags for file {}", fileId, e);
      return ResponseEntity.internalServerError()
          .body(Map.of("error", "Failed to get tags"));
    }
  }

  /**
   * Like a file. Creates a like if not already liked.
   */
  @PostMapping("/{fileId}/like")
  public ResponseEntity<String> likeFile(
      @PathVariable String fileId,
      @RequestHeader("X-User-Email") String userEmail) {
    try {
      boolean liked = fileService.likeFile(fileId, userEmail);
      if (liked) {
        return ResponseEntity.ok("File liked successfully");
      } else {
        return ResponseEntity.ok("File already liked");
      }
    } catch (RuntimeException e) {
      log.error("Failed to like file {}", fileId, e);
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  /**
   * Unlike a file. Removes the like if it exists.
   */
  @DeleteMapping("/{fileId}/like")
  public ResponseEntity<String> unlikeFile(
      @PathVariable String fileId,
      @RequestHeader("X-User-Email") String userEmail) {
    try {
      boolean unliked = fileService.unlikeFile(fileId, userEmail);
      if (unliked) {
        return ResponseEntity.ok("File unliked successfully");
      } else {
        return ResponseEntity.ok("File was not liked");
      }
    } catch (RuntimeException e) {
      log.error("Failed to unlike file {}", fileId, e);
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  /**
   * Check if the current user has liked a file.
   */
  @GetMapping("/{fileId}/like")
  public ResponseEntity<Boolean> isLiked(
      @PathVariable String fileId,
      @RequestHeader("X-User-Email") String userEmail) {
    try {
      boolean isLiked = fileService.isLikedByUser(fileId, userEmail);
      return ResponseEntity.ok(isLiked);
    } catch (Exception e) {
      log.error("Failed to check like status for file {}", fileId, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get the like count for a file.
   */
  @GetMapping("/{fileId}/likes/count")
  public ResponseEntity<Long> getLikeCount(@PathVariable String fileId) {
    try {
      long count = fileService.getLikeCount(fileId);
      return ResponseEntity.ok(count);
    } catch (Exception e) {
      log.error("Failed to get like count for file {}", fileId, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get all files liked by the current user.
   */
  @GetMapping("/liked")
  public ResponseEntity<List<FileMetadataDto>> getLikedFiles(
      @RequestHeader("X-User-Email") String userEmail) {
    try {
      List<FileMetadataDto> likedFiles = fileService.getLikedFiles(userEmail);
      return ResponseEntity.ok(likedFiles);
    } catch (Exception e) {
      log.error("Failed to get liked files for user {}", userEmail, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  // ============ PAGINATED ENDPOINTS ============

  /**
   * List public files with pagination.
   * Supports infinite scroll / lazy loading in the UI.
   *
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param currentUserEmail optional user email for like status
   * @return paginated response with file metadata
   */
  @GetMapping("/public/paginated")
  public ResponseEntity<PageResponse<FileMetadataDto>> listPublicFilesPaginated(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {
    try {
      // Limit max page size to prevent abuse
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.listPublicFilesPaginated(page, size, currentUserEmail);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to list public files (page: {}, size: {})", page, size, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * List user's own files with pagination.
   *
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param ownerEmail user's email from header
   * @return paginated response with file metadata
   */
  @GetMapping("/my-files/paginated")
  public ResponseEntity<PageResponse<FileMetadataDto>> listMyFilesPaginated(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestHeader("X-User-Email") String ownerEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.listMyFilesPaginated(ownerEmail, page, size);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to list files for user {} (page: {}, size: {})", ownerEmail, page, size, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Search public files by filename with pagination.
   *
   * @param search search query for filename
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param currentUserEmail optional user email for like status
   * @return paginated response with matching files
   */
  @GetMapping("/public/search")
  public ResponseEntity<PageResponse<FileMetadataDto>> searchPublicFiles(
      @RequestParam String search,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.searchPublicFiles(search, page, size, currentUserEmail);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to search public files for '{}' (page: {}, size: {})", search, page, size, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Search user's own files by filename with pagination.
   *
   * @param search search query for filename
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param ownerEmail user's email from header
   * @return paginated response with matching files
   */
  @GetMapping("/my-files/search")
  public ResponseEntity<PageResponse<FileMetadataDto>> searchMyFiles(
      @RequestParam String search,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestHeader("X-User-Email") String ownerEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.searchMyFiles(ownerEmail, search, page, size);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to search files for user {} with query '{}' (page: {}, size: {})",
          ownerEmail, search, page, size, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * Get files liked by the current user with pagination.
   *
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param userEmail user's email from header
   * @return paginated response with liked files
   */
  @GetMapping("/liked/paginated")
  public ResponseEntity<PageResponse<FileMetadataDto>> getLikedFilesPaginated(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestHeader("X-User-Email") String userEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.getLikedFilesPaginated(userEmail, page, size);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to get liked files for user {} (page: {}, size: {})", userEmail, page, size, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  // ============ FILTERED & SORTED ENDPOINTS ============

  /**
   * List public files with pagination, filtering, and sorting.
   *
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param fileType file type filter (all, image, video, audio, document, archive)
   * @param sortBy sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
   * @param search optional search query
   * @param searchType search type: "filename" (default) or "tag"
   * @param currentUserEmail optional user email for like status
   * @return paginated response with file metadata
   */
  @GetMapping("/public/filtered")
  public ResponseEntity<PageResponse<FileMetadataDto>> listPublicFilesFiltered(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "all") String fileType,
      @RequestParam(defaultValue = "newest") String sortBy,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "filename") String searchType,
      @RequestHeader(value = "X-User-Email", required = false) String currentUserEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.listPublicFilesFiltered(
          page, size, currentUserEmail, fileType, sortBy, search, searchType);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to list public files with filters (page: {}, size: {}, fileType: {}, sortBy: {}, search: {}, searchType: {})",
          page, size, fileType, sortBy, search, searchType, e);
      return ResponseEntity.internalServerError().build();
    }
  }

  /**
   * List user's own files with pagination, filtering, and sorting.
   *
   * @param page page number (0-indexed)
   * @param size number of items per page (default 20, max 100)
   * @param fileType file type filter (all, image, video, audio, document, archive)
   * @param sortBy sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
   * @param search optional search query
   * @param searchType search type: "filename" (default) or "tag"
   * @param ownerEmail user's email from header
   * @return paginated response with file metadata
   */
  @GetMapping("/my-files/filtered")
  public ResponseEntity<PageResponse<FileMetadataDto>> listMyFilesFiltered(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "all") String fileType,
      @RequestParam(defaultValue = "newest") String sortBy,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "filename") String searchType,
      @RequestHeader("X-User-Email") String ownerEmail) {
    try {
      size = Math.min(size, 100);
      PageResponse<FileMetadataDto> response = fileService.listMyFilesFiltered(
          ownerEmail, page, size, fileType, sortBy, search, searchType);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      log.error("Failed to list files for user {} with filters (page: {}, size: {}, fileType: {}, sortBy: {}, search: {}, searchType: {})",
          ownerEmail, page, size, fileType, sortBy, search, searchType, e);
      return ResponseEntity.internalServerError().build();
    }
  }
}
