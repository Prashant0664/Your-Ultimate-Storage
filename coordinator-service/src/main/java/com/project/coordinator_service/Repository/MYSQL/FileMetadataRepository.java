package com.project.coordinator_service.Repository.MYSQL;

import com.project.coordinator_service.Entity.FileMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, String> {
    // You can add custom queries here if needed, for example:
    Optional<FileMetadata> findByFileName(String fileName);

    // Find all public files
    List<FileMetadata> findByIsPublicTrue();

    // Find all files owned by a specific user
    List<FileMetadata> findByOwnerEmail(String ownerEmail);

    // Find public files with ACTIVE status
    List<FileMetadata> findByIsPublicTrueAndStatus(FileMetadata.UploadStatus status);

    // ============ PAGINATED QUERIES ============

    /**
     * Find public files with ACTIVE status, paginated.
     * Ordered by createdAt descending (newest first).
     */
    Page<FileMetadata> findByIsPublicTrueAndStatusOrderByCreatedAtDesc(
            FileMetadata.UploadStatus status, Pageable pageable);

    /**
     * Find files owned by a specific user, paginated.
     * Excludes deleted files, ordered by createdAt descending.
     */
    Page<FileMetadata> findByOwnerEmailAndStatusNotOrderByCreatedAtDesc(
            String ownerEmail, FileMetadata.UploadStatus status, Pageable pageable);

    /**
     * Find files owned by a specific user with a specific status, paginated.
     */
    Page<FileMetadata> findByOwnerEmailAndStatusOrderByCreatedAtDesc(
            String ownerEmail, FileMetadata.UploadStatus status, Pageable pageable);

    /**
     * Count public active files.
     */
    long countByIsPublicTrueAndStatus(FileMetadata.UploadStatus status);

    /**
     * Count files by owner (excluding deleted).
     */
    long countByOwnerEmailAndStatusNot(String ownerEmail, FileMetadata.UploadStatus status);

    /**
     * Search public files by filename (case-insensitive), paginated.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true AND f.status = :status " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY f.createdAt DESC")
    Page<FileMetadata> searchPublicFilesByFileName(
            @Param("status") FileMetadata.UploadStatus status,
            @Param("search") String search,
            Pageable pageable);

    /**
     * Search user's files by filename (case-insensitive), paginated.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.ownerEmail = :ownerEmail AND f.status != :excludeStatus " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%')) ORDER BY f.createdAt DESC")
    Page<FileMetadata> searchUserFilesByFileName(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("search") String search,
            Pageable pageable);

    // ============ FILTERED & SORTED QUERIES ============

    /**
     * Find public files with filters and dynamic sorting.
     * Uses Pageable for sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true AND f.status = :status")
    Page<FileMetadata> findPublicFilesWithSort(
            @Param("status") FileMetadata.UploadStatus status,
            Pageable pageable);

    /**
     * Find public files filtered by content type pattern with dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true AND f.status = :status " +
           "AND f.contentType LIKE :contentTypePattern")
    Page<FileMetadata> findPublicFilesByContentTypeWithSort(
            @Param("status") FileMetadata.UploadStatus status,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files with file type filter and dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true AND f.status = :status " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<FileMetadata> searchPublicFilesWithSort(
            @Param("status") FileMetadata.UploadStatus status,
            @Param("search") String search,
            Pageable pageable);

    /**
     * Search public files with content type filter and dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true AND f.status = :status " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "AND f.contentType LIKE :contentTypePattern")
    Page<FileMetadata> searchPublicFilesByContentTypeWithSort(
            @Param("status") FileMetadata.UploadStatus status,
            @Param("search") String search,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Find user files with dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.ownerEmail = :ownerEmail AND f.status != :excludeStatus")
    Page<FileMetadata> findUserFilesWithSort(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            Pageable pageable);

    /**
     * Find user files filtered by content type with dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.ownerEmail = :ownerEmail AND f.status != :excludeStatus " +
           "AND f.contentType LIKE :contentTypePattern")
    Page<FileMetadata> findUserFilesByContentTypeWithSort(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files with dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.ownerEmail = :ownerEmail AND f.status != :excludeStatus " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<FileMetadata> searchUserFilesWithSort(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("search") String search,
            Pageable pageable);

    /**
     * Search user files with content type filter and dynamic sorting.
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.ownerEmail = :ownerEmail AND f.status != :excludeStatus " +
           "AND LOWER(f.fileName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "AND f.contentType LIKE :contentTypePattern")
    Page<FileMetadata> searchUserFilesByContentTypeWithSort(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("search") String search,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    // ============ TAG SEARCH QUERIES ============
    // Note: Native queries use database column names (snake_case) for ORDER BY

    /**
     * Search public files by tag - newest first.
     * Uses native query with JSON_SEARCH to find tags within the JSON array.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagNewest(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - oldest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.created_at ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagOldest(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - by name ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.file_name ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagNameAsc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - by name descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.file_name DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagNameDesc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - by size ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.total_size ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagSizeAsc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - by size descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.total_size DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagSizeDesc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - most liked first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.like_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagMostLiked(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag - most viewed first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.view_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagMostViewed(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - newest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeNewest(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - oldest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.created_at ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeOldest(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - name ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.file_name ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeNameAsc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - name descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.file_name DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeNameDesc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - size ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.total_size ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeSizeAsc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - size descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.total_size DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeSizeDesc(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - most liked.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.like_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeMostLiked(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search public files by tag with content type filter - most viewed.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.view_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.is_public = true AND f.status = :#{#activeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchPublicFilesByTagAndContentTypeMostViewed(
            @Param("activeStatus") FileMetadata.UploadStatus activeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    // ============ USER TAG SEARCH QUERIES ============

    /**
     * Search user files by tag - newest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagNewest(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - oldest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.created_at ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagOldest(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - name ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.file_name ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagNameAsc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - name descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.file_name DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagNameDesc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - size ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.total_size ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagSizeAsc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - size descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.total_size DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagSizeDesc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - most liked.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.like_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagMostLiked(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag - most viewed.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "ORDER BY f.view_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagMostViewed(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - newest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeNewest(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - oldest first.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.created_at ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeOldest(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - name ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.file_name ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeNameAsc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - name descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.file_name DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeNameDesc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - size ascending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.total_size ASC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeSizeAsc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - size descending.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.total_size DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeSizeDesc(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - most liked.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.like_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeMostLiked(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);

    /**
     * Search user files by tag with content type filter - most viewed.
     */
    @Query(value = "SELECT * FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern ORDER BY f.view_count DESC",
           countQuery = "SELECT COUNT(*) FROM file_metadata f WHERE f.owner_email = :ownerEmail AND f.status != :#{#excludeStatus.name()} " +
           "AND JSON_SEARCH(LOWER(f.tags), 'one', CONCAT('%', :tag, '%')) IS NOT NULL " +
           "AND f.content_type LIKE :contentTypePattern",
           nativeQuery = true)
    Page<FileMetadata> searchUserFilesByTagAndContentTypeMostViewed(
            @Param("ownerEmail") String ownerEmail,
            @Param("excludeStatus") FileMetadata.UploadStatus excludeStatus,
            @Param("tag") String tag,
            @Param("contentTypePattern") String contentTypePattern,
            Pageable pageable);
}