package com.project.search_service.Controller;

import com.project.search_service.Document.FileSearchDocument;
import com.project.search_service.Repository.FileSearchRepository;
import com.project.search_service.Service.AdvancedSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Slf4j
public class SearchController {

  private final FileSearchRepository searchRepository;
  private final AdvancedSearchService advancedSearchService;

  /**
   * Search all files by name (requires authentication via gateway).
   */
  @GetMapping
  public ResponseEntity<List<FileSearchDocument>> search(@RequestParam String name) {
    return ResponseEntity.ok(searchRepository.findByFileNameContainingIgnoreCase(name));
  }

  /**
   * DISCOVERY: Search only PUBLIC files by name.
   * No authentication required to view the list.
   */
  @GetMapping("/public")
  public ResponseEntity<List<FileSearchDocument>> searchPublic(@RequestParam String name) {
    log.info("Public search request for: {}", name);
    List<FileSearchDocument> results = searchRepository.findByFileNameContainingIgnoreCaseAndIsPublicTrue(name);
    return ResponseEntity.ok(results);
  }

  /**
   * DISCOVERY: List all public files.
   * No authentication required.
   */
  @GetMapping("/public/all")
  public ResponseEntity<List<FileSearchDocument>> listAllPublic() {
    log.info("Listing all public files");
    List<FileSearchDocument> results = searchRepository.findByIsPublicTrue();
    return ResponseEntity.ok(results);
  }

  /**
   * MY FILES: Get files owned by the current user.
   * Requires X-User-Email header (set by API Gateway after JWT validation).
   */
  @GetMapping("/my-files")
  public ResponseEntity<List<FileSearchDocument>> myFiles(
      @RequestHeader("X-User-Email") String ownerEmail) {
    log.info("Fetching files for user: {}", ownerEmail);
    List<FileSearchDocument> results = searchRepository.findByOwnerEmail(ownerEmail);
    return ResponseEntity.ok(results);
  }

  /**
   * MY FILES: Search user's own files by name.
   * Requires X-User-Email header (set by API Gateway after JWT validation).
   */
  @GetMapping("/my-files/search")
  public ResponseEntity<List<FileSearchDocument>> searchMyFiles(
      @RequestHeader("X-User-Email") String ownerEmail,
      @RequestParam String name) {
    log.info("Searching files for user {} with name: {}", ownerEmail, name);
    List<FileSearchDocument> results = searchRepository.findByOwnerEmailAndFileNameContainingIgnoreCase(ownerEmail, name);
    return ResponseEntity.ok(results);
  }

  // ============ ADVANCED SEARCH (Multi-field + Tags) ============

  /**
   * DISCOVERY: Advanced multi-field search across fileName and tags.
   * Uses fuzzy matching and boosts fileName matches.
   * No authentication required.
   */
  @GetMapping("/public/advanced")
  public ResponseEntity<List<FileSearchDocument>> advancedSearchPublic(@RequestParam String query) {
    log.info("Advanced public search for: {}", query);
    List<FileSearchDocument> results = advancedSearchService.multiFieldSearch(query, true);
    return ResponseEntity.ok(results);
  }

  /**
   * DISCOVERY: Search public files by exact tag.
   * No authentication required.
   */
  @GetMapping("/public/tag")
  public ResponseEntity<List<FileSearchDocument>> searchByTagPublic(@RequestParam String tag) {
    log.info("Public tag search for: {}", tag);
    List<FileSearchDocument> results = advancedSearchService.searchByTag(tag, true);
    return ResponseEntity.ok(results);
  }

  /**
   * MY FILES: Advanced multi-field search across user's files.
   * Searches fileName and tags with fuzzy matching.
   * Requires X-User-Email header.
   */
  @GetMapping("/my-files/advanced")
  public ResponseEntity<List<FileSearchDocument>> advancedSearchMyFiles(
      @RequestHeader("X-User-Email") String ownerEmail,
      @RequestParam String query) {
    log.info("Advanced search for user {} with query: {}", ownerEmail, query);
    List<FileSearchDocument> results = advancedSearchService.multiFieldSearchForUser(query, ownerEmail);
    return ResponseEntity.ok(results);
  }

  /**
   * MY FILES: Search user's files by exact tag.
   * Requires X-User-Email header.
   */
  @GetMapping("/my-files/tag")
  public ResponseEntity<List<FileSearchDocument>> searchMyFilesByTag(
      @RequestHeader("X-User-Email") String ownerEmail,
      @RequestParam String tag) {
    log.info("Tag search for user {} with tag: {}", ownerEmail, tag);
    List<FileSearchDocument> results = searchRepository.findByOwnerEmailAndTags(ownerEmail, tag.toLowerCase().trim());
    return ResponseEntity.ok(results);
  }
}
