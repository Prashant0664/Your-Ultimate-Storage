package com.project.snapshot_service.service;

import com.project.shared.dto.FileChunkInfo;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.processor.ProcessorRegistry;
import com.project.snapshot_service.processor.SnapshotProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SnapshotGenerationServiceTest {

    @Mock
    private FileDownloadService fileDownloadService;

    @Mock
    private ProcessorRegistry processorRegistry;

    @Mock
    private SnapshotProcessor mockProcessor;

    private SnapshotGenerationService service;

    @BeforeEach
    void setUp() {
        service = new SnapshotGenerationService(fileDownloadService, processorRegistry);
        ReflectionTestUtils.setField(service, "maxFileSizeMb", 100);
    }

    @Nested
    @DisplayName("generateThumbnail tests")
    class GenerateThumbnailTests {

        @Test
        @DisplayName("should successfully generate thumbnail for small file")
        void shouldGenerateThumbnailForSmallFile() throws Exception {
            // Arrange
            String fileId = "test-file-id";
            String contentType = "image/jpeg";
            String fileName = "test.jpg";
            byte[] fileData = new byte[]{1, 2, 3, 4, 5};
            byte[] thumbnailData = new byte[]{10, 20, 30};

            FileChunkInfo fileInfo = FileChunkInfo.builder()
                    .fileId(fileId)
                    .totalSize(1000L)
                    .build();

            SnapshotResult expectedResult = SnapshotResult.success(
                    thumbnailData, "image/jpeg", 200, 200, SnapshotResult.ProcessorType.IMAGE);

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenReturn(fileInfo);
            when(fileDownloadService.downloadFile(fileId)).thenReturn(new ByteArrayInputStream(fileData));
            when(mockProcessor.process(any(InputStream.class), eq(contentType), eq(fileName)))
                    .thenReturn(expectedResult);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, fileName);

            // Assert
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(thumbnailData);
            verify(fileDownloadService).downloadFile(fileId);
            verify(fileDownloadService, never()).downloadPartial(anyString(), anyLong());
        }

        @Test
        @DisplayName("should download partial for large files")
        void shouldDownloadPartialForLargeFiles() throws Exception {
            // Arrange
            String fileId = "large-file-id";
            String contentType = "image/jpeg";
            String fileName = "large.jpg";
            byte[] partialData = new byte[]{1, 2, 3};
            byte[] thumbnailData = new byte[]{10, 20};

            FileChunkInfo fileInfo = FileChunkInfo.builder()
                    .fileId(fileId)
                    .totalSize(200L * 1024 * 1024) // 200MB - larger than max
                    .build();

            SnapshotResult expectedResult = SnapshotResult.success(
                    thumbnailData, "image/jpeg", 200, 200, SnapshotResult.ProcessorType.IMAGE);

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenReturn(fileInfo);
            when(fileDownloadService.downloadPartial(eq(fileId), anyLong())).thenReturn(partialData);
            when(mockProcessor.process(any(InputStream.class), eq(contentType), eq(fileName)))
                    .thenReturn(expectedResult);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, fileName);

            // Assert
            assertThat(result.isSuccess()).isTrue();
            verify(fileDownloadService).downloadPartial(eq(fileId), eq(100L * 1024 * 1024));
            verify(fileDownloadService, never()).downloadFile(anyString());
        }

        @Test
        @DisplayName("should return failure when file not found")
        void shouldReturnFailureWhenFileNotFound() {
            // Arrange
            String fileId = "non-existent-file";
            String contentType = "image/jpeg";

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenReturn(null);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, "test.jpg");

            // Assert
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("File not found");
        }

        @Test
        @DisplayName("should return failure when download returns empty data")
        void shouldReturnFailureWhenDownloadEmpty() throws Exception {
            // Arrange
            String fileId = "empty-file";
            String contentType = "image/jpeg";

            FileChunkInfo fileInfo = FileChunkInfo.builder()
                    .fileId(fileId)
                    .totalSize(1000L)
                    .build();

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenReturn(fileInfo);
            when(fileDownloadService.downloadFile(fileId)).thenReturn(new ByteArrayInputStream(new byte[0]));
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, "test.jpg");

            // Assert
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("Failed to download file");
        }

        @Test
        @DisplayName("should return failure when processing fails")
        void shouldReturnFailureWhenProcessingFails() throws Exception {
            // Arrange
            String fileId = "test-file";
            String contentType = "image/jpeg";
            byte[] fileData = new byte[]{1, 2, 3};

            FileChunkInfo fileInfo = FileChunkInfo.builder()
                    .fileId(fileId)
                    .totalSize(1000L)
                    .build();

            SnapshotResult failureResult = SnapshotResult.failure(
                    "Processing failed", SnapshotResult.ProcessorType.IMAGE);

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenReturn(fileInfo);
            when(fileDownloadService.downloadFile(fileId)).thenReturn(new ByteArrayInputStream(fileData));
            when(mockProcessor.process(any(InputStream.class), anyString(), anyString()))
                    .thenReturn(failureResult);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, "test.jpg");

            // Assert
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).isEqualTo("Processing failed");
        }

        @Test
        @DisplayName("should handle exceptions gracefully")
        void shouldHandleExceptionsGracefully() throws Exception {
            // Arrange
            String fileId = "error-file";
            String contentType = "image/jpeg";

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(fileDownloadService.getFileInfo(fileId)).thenThrow(new RuntimeException("Network error"));
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.IMAGE);

            // Act
            SnapshotResult result = service.generateThumbnail(fileId, contentType, "test.jpg");

            // Assert
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("Network error");
        }
    }

    @Nested
    @DisplayName("generateDefaultIcon tests")
    class GenerateDefaultIconTests {

        @Test
        @DisplayName("should return default icon from processor")
        void shouldReturnDefaultIcon() {
            // Arrange
            String contentType = "text/plain";
            byte[] iconData = new byte[]{1, 2, 3, 4};

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(mockProcessor.getDefaultIcon()).thenReturn(iconData);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.DEFAULT);

            // Act
            SnapshotResult result = service.generateDefaultIcon(contentType);

            // Assert
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isEqualTo(iconData);
            assertThat(result.getContentType()).isEqualTo("image/png");
        }

        @Test
        @DisplayName("should return failure when no icon available")
        void shouldReturnFailureWhenNoIcon() {
            // Arrange
            String contentType = "unknown/type";

            when(processorRegistry.getProcessor(contentType)).thenReturn(mockProcessor);
            when(mockProcessor.getDefaultIcon()).thenReturn(new byte[0]);
            when(mockProcessor.getProcessorType()).thenReturn(SnapshotResult.ProcessorType.DEFAULT);

            // Act
            SnapshotResult result = service.generateDefaultIcon(contentType);

            // Assert
            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("No default icon available");
        }
    }
}
