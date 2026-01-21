package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ThumbnailProperties;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.IconGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultProcessorTest {

    @Mock
    private IconGenerator iconGenerator;

    private ThumbnailProperties thumbnailProperties;
    private DefaultProcessor defaultProcessor;

    @BeforeEach
    void setUp() {
        thumbnailProperties = new ThumbnailProperties();
        thumbnailProperties.setWidth(200);
        thumbnailProperties.setHeight(200);

        defaultProcessor = new DefaultProcessor(thumbnailProperties, iconGenerator);
    }

    @Nested
    @DisplayName("supports tests")
    class SupportsTests {

        @Test
        @DisplayName("should support any content type")
        void shouldSupportAnyContentType() {
            assertThat(defaultProcessor.supports("application/json")).isTrue();
            assertThat(defaultProcessor.supports("text/plain")).isTrue();
            assertThat(defaultProcessor.supports("application/octet-stream")).isTrue();
            assertThat(defaultProcessor.supports("unknown/type")).isTrue();
        }

        @Test
        @DisplayName("should support null content type")
        void shouldSupportNull() {
            assertThat(defaultProcessor.supports(null)).isTrue();
        }
    }

    @Nested
    @DisplayName("process tests")
    class ProcessTests {

        @Test
        @DisplayName("should return archive icon for zip files")
        void shouldReturnArchiveIconForZip() {
            byte[] archiveIcon = new byte[]{1, 2, 3, 4};
            when(iconGenerator.generateArchiveIcon()).thenReturn(archiveIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, "application/zip", "test.zip");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(archiveIcon);
            assertThat(result.getContentType()).isEqualTo("image/png");
        }

        @Test
        @DisplayName("should return code icon for JavaScript files")
        void shouldReturnCodeIconForJs() {
            byte[] codeIcon = new byte[]{5, 6, 7, 8};
            when(iconGenerator.generateCodeIcon()).thenReturn(codeIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, "application/javascript", "app.js");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(codeIcon);
        }

        @Test
        @DisplayName("should return document icon for Word files")
        void shouldReturnDocumentIconForWord() {
            byte[] documentIcon = new byte[]{9, 10, 11};
            when(iconGenerator.generateDocumentIcon()).thenReturn(documentIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, "application/msword", "doc.doc");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(documentIcon);
        }

        @Test
        @DisplayName("should return audio icon for MP3 files")
        void shouldReturnAudioIconForMp3() {
            byte[] audioIcon = new byte[]{12, 13, 14};
            when(iconGenerator.generateAudioIcon()).thenReturn(audioIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, "audio/mp3", "song.mp3");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(audioIcon);
        }

        @Test
        @DisplayName("should return default icon for unknown types")
        void shouldReturnDefaultIconForUnknown() {
            byte[] defaultIcon = new byte[]{15, 16, 17};
            when(iconGenerator.generateDefaultIcon()).thenReturn(defaultIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, "unknown/type", "file.xyz");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(defaultIcon);
        }

        @Test
        @DisplayName("should use file extension when content type is null")
        void shouldUseExtensionWhenContentTypeNull() {
            byte[] archiveIcon = new byte[]{18, 19, 20};
            when(iconGenerator.generateArchiveIcon()).thenReturn(archiveIcon);

            InputStream input = new ByteArrayInputStream(new byte[0]);
            SnapshotResult result = defaultProcessor.process(input, null, "archive.zip");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(archiveIcon);
        }
    }

    @Nested
    @DisplayName("getProcessorType tests")
    class GetProcessorTypeTests {

        @Test
        @DisplayName("should return DEFAULT processor type")
        void shouldReturnDefaultType() {
            assertThat(defaultProcessor.getProcessorType()).isEqualTo(SnapshotResult.ProcessorType.DEFAULT);
        }
    }

    @Nested
    @DisplayName("getPriority tests")
    class GetPriorityTests {

        @Test
        @DisplayName("should have lowest priority")
        void shouldHaveLowestPriority() {
            assertThat(defaultProcessor.getPriority()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("getDefaultIcon tests")
    class GetDefaultIconTests {

        @Test
        @DisplayName("should return generated default icon")
        void shouldReturnGeneratedDefaultIcon() {
            byte[] defaultIcon = new byte[]{21, 22, 23};
            when(iconGenerator.generateDefaultIcon()).thenReturn(defaultIcon);

            byte[] icon = defaultProcessor.getDefaultIcon();

            assertThat(icon).isEqualTo(defaultIcon);
        }
    }
}
