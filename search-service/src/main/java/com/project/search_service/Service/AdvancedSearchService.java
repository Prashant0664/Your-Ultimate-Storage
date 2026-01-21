package com.project.search_service.Service;

import com.project.search_service.Document.FileSearchDocument;

import java.util.List;

/**
 * Advanced search service for multi-field search with fuzzy matching.
 */
public interface AdvancedSearchService {

    /**
     * Search files across fileName and tags fields with fuzzy matching.
     * fileName matches are boosted (weighted higher) than tag matches.
     *
     * @param query      the search query
     * @param onlyPublic if true, only search public files
     * @return list of matching files, sorted by relevance
     */
    List<FileSearchDocument> multiFieldSearch(String query, boolean onlyPublic);

    /**
     * Search files by exact tag match.
     *
     * @param tag        the exact tag to search for
     * @param onlyPublic if true, only search public files
     * @return list of files with the specified tag
     */
    List<FileSearchDocument> searchByTag(String tag, boolean onlyPublic);

    /**
     * Search user's files across fileName and tags fields.
     *
     * @param query      the search query
     * @param ownerEmail the owner's email
     * @return list of matching files
     */
    List<FileSearchDocument> multiFieldSearchForUser(String query, String ownerEmail);
}
