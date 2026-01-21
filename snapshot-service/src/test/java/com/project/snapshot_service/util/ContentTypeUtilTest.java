package com.project.snapshot_service.util;

import com.project.snapshot_service.config.ContentTypeProperties;
import com.project.snapshot_service.dto.SnapshotResult.ProcessorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContentTypeUtilTest {

    private ContentTypeUtil contentTypeUtil;
    private ContentTypeProperties properties;

    @BeforeEach
    void setUp() {
        properties = new ContentTypeProperties();
        properties.setImages(List.of("image/jpeg", "image/png", "image/gif", "image/webp"));
        properties.setDocuments(List.of("application/pdf"));
        properties.setVideos(List.of("video/mp4", "video/quicktime", "video/webm"));
        properties.setSkip(List.of("application/zip", "application/x-rar", "application/octet-stream"));

        contentTypeUtil = new ContentTypeUtil(properties);
    }

    @Nested
    @DisplayName("getProcessorType tests")
    class GetProcessorTypeTests {

        @Test
        @DisplayName("should return IMAGE processor for JPEG")
        void shouldReturnImageForJpeg() {
            assertThat(contentTypeUtil.getProcessorType("image/jpeg")).isEqualTo(ProcessorType.IMAGE);
        }

        @Test
        @DisplayName("should return IMAGE processor for PNG")
        void shouldReturnImageForPng() {
            assertThat(contentTypeUtil.getProcessorType("image/png")).isEqualTo(ProcessorType.IMAGE);
        }

        @Test
        @DisplayName("should return PDF processor for PDF documents")
        void shouldReturnPdfForPdf() {
            assertThat(contentTypeUtil.getProcessorType("application/pdf")).isEqualTo(ProcessorType.PDF);
        }

        @Test
        @DisplayName("should return VIDEO processor for MP4")
        void shouldReturnVideoForMp4() {
            assertThat(contentTypeUtil.getProcessorType("video/mp4")).isEqualTo(ProcessorType.VIDEO);
        }

        @Test
        @DisplayName("should return DEFAULT processor for unknown types")
        void shouldReturnDefaultForUnknown() {
            assertThat(contentTypeUtil.getProcessorType("application/json")).isEqualTo(ProcessorType.DEFAULT);
        }

        @Test
        @DisplayName("should return DEFAULT processor for null content type")
        void shouldReturnDefaultForNull() {
            assertThat(contentTypeUtil.getProcessorType(null)).isEqualTo(ProcessorType.DEFAULT);
        }

        @Test
        @DisplayName("should return DEFAULT processor for blank content type")
        void shouldReturnDefaultForBlank() {
            assertThat(contentTypeUtil.getProcessorType("  ")).isEqualTo(ProcessorType.DEFAULT);
        }

        @Test
        @DisplayName("should handle case-insensitive content types")
        void shouldHandleCaseInsensitive() {
            assertThat(contentTypeUtil.getProcessorType("IMAGE/JPEG")).isEqualTo(ProcessorType.IMAGE);
            assertThat(contentTypeUtil.getProcessorType("Application/PDF")).isEqualTo(ProcessorType.PDF);
        }
    }

    @Nested
    @DisplayName("isSupported tests")
    class IsSupportedTests {

        @Test
        @DisplayName("should return true for supported image types")
        void shouldReturnTrueForImages() {
            assertThat(contentTypeUtil.isSupported("image/jpeg")).isTrue();
            assertThat(contentTypeUtil.isSupported("image/png")).isTrue();
            assertThat(contentTypeUtil.isSupported("image/gif")).isTrue();
        }

        @Test
        @DisplayName("should return true for supported document types")
        void shouldReturnTrueForDocuments() {
            assertThat(contentTypeUtil.isSupported("application/pdf")).isTrue();
        }

        @Test
        @DisplayName("should return true for supported video types")
        void shouldReturnTrueForVideos() {
            assertThat(contentTypeUtil.isSupported("video/mp4")).isTrue();
            assertThat(contentTypeUtil.isSupported("video/webm")).isTrue();
        }

        @Test
        @DisplayName("should return false for skip types")
        void shouldReturnFalseForSkipTypes() {
            assertThat(contentTypeUtil.isSupported("application/zip")).isFalse();
            assertThat(contentTypeUtil.isSupported("application/octet-stream")).isFalse();
        }

        @Test
        @DisplayName("should return false for null content type")
        void shouldReturnFalseForNull() {
            assertThat(contentTypeUtil.isSupported(null)).isFalse();
        }

        @Test
        @DisplayName("should return false for unsupported types")
        void shouldReturnFalseForUnsupported() {
            assertThat(contentTypeUtil.isSupported("text/plain")).isFalse();
            assertThat(contentTypeUtil.isSupported("application/json")).isFalse();
        }
    }

    @Nested
    @DisplayName("shouldSkip tests")
    class ShouldSkipTests {

        @Test
        @DisplayName("should return true for zip files")
        void shouldReturnTrueForZip() {
            assertThat(contentTypeUtil.shouldSkip("application/zip")).isTrue();
        }

        @Test
        @DisplayName("should return true for rar files")
        void shouldReturnTrueForRar() {
            assertThat(contentTypeUtil.shouldSkip("application/x-rar-compressed")).isTrue();
        }

        @Test
        @DisplayName("should return true for octet-stream")
        void shouldReturnTrueForOctetStream() {
            assertThat(contentTypeUtil.shouldSkip("application/octet-stream")).isTrue();
        }

        @Test
        @DisplayName("should return false for images")
        void shouldReturnFalseForImages() {
            assertThat(contentTypeUtil.shouldSkip("image/jpeg")).isFalse();
        }

        @Test
        @DisplayName("should return true for null")
        void shouldReturnTrueForNull() {
            assertThat(contentTypeUtil.shouldSkip(null)).isTrue();
        }
    }

    @Nested
    @DisplayName("isImage tests")
    class IsImageTests {

        @Test
        @DisplayName("should return true for image content types")
        void shouldReturnTrueForImages() {
            assertThat(contentTypeUtil.isImage("image/jpeg")).isTrue();
            assertThat(contentTypeUtil.isImage("image/png")).isTrue();
            assertThat(contentTypeUtil.isImage("image/gif")).isTrue();
            assertThat(contentTypeUtil.isImage("image/webp")).isTrue();
        }

        @Test
        @DisplayName("should return false for non-image types")
        void shouldReturnFalseForNonImages() {
            assertThat(contentTypeUtil.isImage("application/pdf")).isFalse();
            assertThat(contentTypeUtil.isImage("video/mp4")).isFalse();
        }

        @Test
        @DisplayName("should return false for null")
        void shouldReturnFalseForNull() {
            assertThat(contentTypeUtil.isImage(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("getCategory tests")
    class GetCategoryTests {

        @Test
        @DisplayName("should return correct category names")
        void shouldReturnCorrectCategories() {
            assertThat(contentTypeUtil.getCategory("image/jpeg")).isEqualTo("Image");
            assertThat(contentTypeUtil.getCategory("application/pdf")).isEqualTo("Document");
            assertThat(contentTypeUtil.getCategory("video/mp4")).isEqualTo("Video");
            assertThat(contentTypeUtil.getCategory("text/plain")).isEqualTo("Other");
        }
    }
}
