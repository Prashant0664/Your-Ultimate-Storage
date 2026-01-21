package com.project.search_service.Repository;

import com.project.search_service.Document.FileSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FileSearchRepository extends ElasticsearchRepository<FileSearchDocument, String> {

    // Spring Data ES will automatically turn this into a 'wildcard' or 'match' query
    List<FileSearchDocument> findByFileNameContainingIgnoreCase(String fileName);

    // Search ONLY public files by name (for Discovery page)
    List<FileSearchDocument> findByFileNameContainingIgnoreCaseAndIsPublicTrue(String fileName);

    // Get all public files (for Discovery page listing)
    List<FileSearchDocument> findByIsPublicTrue();

    // Get files by owner (for "My Files" page)
    List<FileSearchDocument> findByOwnerEmail(String ownerEmail);

    // Search files by owner and name
    List<FileSearchDocument> findByOwnerEmailAndFileNameContainingIgnoreCase(String ownerEmail, String fileName);

    // ============ TAG-BASED SEARCH ============

    // Find public files by exact tag match
    List<FileSearchDocument> findByTagsAndIsPublicTrue(String tag);

    // Find files by exact tag (all files)
    List<FileSearchDocument> findByTags(String tag);

    // Find files by owner and tag
    List<FileSearchDocument> findByOwnerEmailAndTags(String ownerEmail, String tag);

    // Find public files containing tag (for tag filtering)
    List<FileSearchDocument> findByTagsContainingAndIsPublicTrue(String tag);
}