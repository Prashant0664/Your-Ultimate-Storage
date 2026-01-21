package com.project.search_service.ServiceImpl;

import com.project.search_service.Document.FileSearchDocument;
import com.project.search_service.Service.AdvancedSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Advanced search service implementation using ElasticsearchOperations
 * for multi-field search with fuzzy matching and boosting.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AdvancedSearchServiceImpl implements AdvancedSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    @Override
    public List<FileSearchDocument> multiFieldSearch(String query, boolean onlyPublic) {
        log.info("Multi-field search for '{}', onlyPublic: {}", query, onlyPublic);

        // Build the query using the Elasticsearch Java client
        NativeQuery searchQuery;

        if (onlyPublic) {
            searchQuery = NativeQuery.builder()
                .withQuery(q -> q
                    .bool(b -> b
                        .must(m -> m
                            .multiMatch(mm -> mm
                                .query(query)
                                .fields("fileName^2", "tags") // Boost fileName by 2x
                                .fuzziness("AUTO") // Handle typos
                            )
                        )
                        .filter(f -> f
                            .term(t -> t.field("isPublic").value(true))
                        )
                    )
                )
                .build();
        } else {
            searchQuery = NativeQuery.builder()
                .withQuery(q -> q
                    .multiMatch(mm -> mm
                        .query(query)
                        .fields("fileName^2", "tags")
                        .fuzziness("AUTO")
                    )
                )
                .build();
        }

        SearchHits<FileSearchDocument> hits = elasticsearchOperations.search(
            searchQuery, FileSearchDocument.class);

        List<FileSearchDocument> results = hits.getSearchHits().stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());

        log.info("Found {} results for query '{}'", results.size(), query);
        return results;
    }

    @Override
    public List<FileSearchDocument> searchByTag(String tag, boolean onlyPublic) {
        log.info("Search by tag '{}', onlyPublic: {}", tag, onlyPublic);

        String normalizedTag = tag.toLowerCase().trim();

        NativeQuery searchQuery;

        if (onlyPublic) {
            searchQuery = NativeQuery.builder()
                .withQuery(q -> q
                    .bool(b -> b
                        .must(m -> m
                            .term(t -> t.field("tags").value(normalizedTag))
                        )
                        .filter(f -> f
                            .term(t -> t.field("isPublic").value(true))
                        )
                    )
                )
                .build();
        } else {
            searchQuery = NativeQuery.builder()
                .withQuery(q -> q
                    .term(t -> t.field("tags").value(normalizedTag))
                )
                .build();
        }

        SearchHits<FileSearchDocument> hits = elasticsearchOperations.search(
            searchQuery, FileSearchDocument.class);

        List<FileSearchDocument> results = hits.getSearchHits().stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());

        log.info("Found {} files with tag '{}'", results.size(), tag);
        return results;
    }

    @Override
    public List<FileSearchDocument> multiFieldSearchForUser(String query, String ownerEmail) {
        log.info("Multi-field search for user '{}' with query '{}'", ownerEmail, query);

        NativeQuery searchQuery = NativeQuery.builder()
            .withQuery(q -> q
                .bool(b -> b
                    .must(m -> m
                        .multiMatch(mm -> mm
                            .query(query)
                            .fields("fileName^2", "tags")
                            .fuzziness("AUTO")
                        )
                    )
                    .filter(f -> f
                        .term(t -> t.field("ownerEmail").value(ownerEmail))
                    )
                )
            )
            .build();

        SearchHits<FileSearchDocument> hits = elasticsearchOperations.search(
            searchQuery, FileSearchDocument.class);

        List<FileSearchDocument> results = hits.getSearchHits().stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());

        log.info("Found {} results for user '{}' with query '{}'", results.size(), ownerEmail, query);
        return results;
    }
}
