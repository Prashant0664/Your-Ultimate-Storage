package com.project.coordinator_service.Service;

import com.project.coordinator_service.DTO.FileMetadataDto;
import com.project.coordinator_service.DTO.PageResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

  /**
   * Upload a file with optional tags and custom filename.
   *
   * @param file       the file to upload
   * @param ownerEmail owner's email
   * @param isPublic   whether the file is public
   * @param tags       optional list of tags (can be null)
   * @param fileName   optional custom filename (uses original if null/empty)
   * @return the file ID
   */
  String uploadFile(MultipartFile file, String ownerEmail, boolean isPublic, List<String> tags, String fileName) throws Exception;

  void downloadFile(String fileId, String currentUserEmail, HttpServletResponse response) throws Exception;

  // ============ TAG MANAGEMENT ============

  /**
   * Update tags for a file. Only the owner can update tags.
   *
   * @param fileId           the file ID
   * @param currentUserEmail the requesting user's email
   * @param tags             new list of tags
   * @throws SecurityException if user is not the owner
   */
  void updateFileTags(String fileId, String currentUserEmail, List<String> tags) throws Exception;

  /**
   * Get tags for a file.
   *
   * @param fileId the file ID
   * @return list of tags
   */
  List<String> getFileTags(String fileId);

  List<FileMetadataDto> listPublicFiles();

  List<FileMetadataDto> listPublicFiles(String currentUserEmail);

  List<FileMetadataDto> listMyFiles(String ownerEmail);

  void updateFileVisibility(String fileId, String currentUserEmail, boolean isPublic) throws Exception;

  void deleteFile(String fileId, String currentUserEmail) throws Exception;

  /**
   * Like a file. Returns true if like was added, false if already liked.
   */
  boolean likeFile(String fileId, String userEmail);

  /**
   * Unlike a file. Returns true if like was removed, false if not liked.
   */
  boolean unlikeFile(String fileId, String userEmail);

  /**
   * Check if a user has liked a file.
   */
  boolean isLikedByUser(String fileId, String userEmail);

  /**
   * Get the like count for a file.
   */
  long getLikeCount(String fileId);

  /**
   * Get files liked by a user.
   */
  List<FileMetadataDto> getLikedFiles(String userEmail);

  // ============ PAGINATED METHODS ============

  /**
   * List public files with pagination.
   *
   * @param page             page number (0-indexed)
   * @param size             number of items per page
   * @param currentUserEmail current user's email (for like status), can be null
   * @return paginated response with file metadata
   */
  PageResponse<FileMetadataDto> listPublicFilesPaginated(int page, int size, String currentUserEmail);

  /**
   * List user's own files with pagination.
   *
   * @param ownerEmail owner's email
   * @param page       page number (0-indexed)
   * @param size       number of items per page
   * @return paginated response with file metadata
   */
  PageResponse<FileMetadataDto> listMyFilesPaginated(String ownerEmail, int page, int size);

  /**
   * Search public files by filename with pagination.
   *
   * @param search           search query for filename
   * @param page             page number (0-indexed)
   * @param size             number of items per page
   * @param currentUserEmail current user's email (for like status), can be null
   * @return paginated response with matching files
   */
  PageResponse<FileMetadataDto> searchPublicFiles(String search, int page, int size, String currentUserEmail);

  /**
   * Search user's own files by filename with pagination.
   *
   * @param ownerEmail owner's email
   * @param search     search query for filename
   * @param page       page number (0-indexed)
   * @param size       number of items per page
   * @return paginated response with matching files
   */
  PageResponse<FileMetadataDto> searchMyFiles(String ownerEmail, String search, int page, int size);

  /**
   * Get files liked by a user with pagination.
   *
   * @param userEmail user's email
   * @param page      page number (0-indexed)
   * @param size      number of items per page
   * @return paginated response with liked files
   */
  PageResponse<FileMetadataDto> getLikedFilesPaginated(String userEmail, int page, int size);

  // ============ PAGINATED METHODS WITH FILTERS ============

  /**
   * List public files with pagination, filtering, and sorting.
   *
   * @param page             page number (0-indexed)
   * @param size             number of items per page
   * @param currentUserEmail current user's email (for like status), can be null
   * @param fileType         file type filter (all, image, video, audio, document, archive)
   * @param sortBy           sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
   * @param search           search query (optional)
   * @param searchType       search type: "filename" (default) or "tag"
   * @return paginated response with file metadata
   */
  PageResponse<FileMetadataDto> listPublicFilesFiltered(int page, int size, String currentUserEmail,
                                                         String fileType, String sortBy, String search, String searchType);

  /**
   * List user's own files with pagination, filtering, and sorting.
   *
   * @param ownerEmail owner's email
   * @param page       page number (0-indexed)
   * @param size       number of items per page
   * @param fileType   file type filter (all, image, video, audio, document, archive)
   * @param sortBy     sort option (newest, oldest, name_asc, name_desc, size_asc, size_desc, most_liked, most_viewed)
   * @param search     search query (optional)
   * @param searchType search type: "filename" (default) or "tag"
   * @return paginated response with file metadata
   */
  PageResponse<FileMetadataDto> listMyFilesFiltered(String ownerEmail, int page, int size,
                                                     String fileType, String sortBy, String search, String searchType);
}
