package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ContentTypeProperties;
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

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImageProcessorTest {

    @Mock
    private IconGenerator iconGenerator;

    private ThumbnailProperties thumbnailProperties;
    private ContentTypeProperties contentTypeProperties;
    private ImageProcessor imageProcessor;

    @BeforeEach
    void setUp() {
        thumbnailProperties = new ThumbnailProperties();
        thumbnailProperties.setWidth(200);
        thumbnailProperties.setHeight(200);
        thumbnailProperties.setQuality(0.85);
        thumbnailProperties.setFormat("jpeg");

        contentTypeProperties = new ContentTypeProperties();
        contentTypeProperties.setImages(List.of("image/jpeg", "image/png", "image/gif", "image/webp"));

        imageProcessor = new ImageProcessor(thumbnailProperties, contentTypeProperties, iconGenerator);
    }

    @Nested
    @DisplayName("supports tests")
    class SupportsTests {

        @Test
        @DisplayName("should support JPEG images")
        void shouldSupportJpeg() {
            assertThat(imageProcessor.supports("image/jpeg")).isTrue();
        }

        @Test
        @DisplayName("should support PNG images")
        void shouldSupportPng() {
            assertThat(imageProcessor.supports("image/png")).isTrue();
        }

        @Test
        @DisplayName("should support GIF images")
        void shouldSupportGif() {
            assertThat(imageProcessor.supports("image/gif")).isTrue();
        }

        @Test
        @DisplayName("should not support PDF")
        void shouldNotSupportPdf() {
            assertThat(imageProcessor.supports("application/pdf")).isFalse();
        }

        @Test
        @DisplayName("should not support null content type")
        void shouldNotSupportNull() {
            assertThat(imageProcessor.supports(null)).isFalse();
        }

        @Test
        @DisplayName("should handle case-insensitive content types")
        void shouldHandleCaseInsensitive() {
            assertThat(imageProcessor.supports("IMAGE/JPEG")).isTrue();
            assertThat(imageProcessor.supports("Image/Png")).isTrue();
        }
    }

    @Nested
    @DisplayName("process tests")
    class ProcessTests {

        @Test
        @DisplayName("should successfully process a valid JPEG image")
        void shouldProcessValidJpeg() throws Exception {
            // Create a test image
            BufferedImage testImage = createTestImage(400, 300, Color.BLUE);
            InputStream input = imageToInputStream(testImage, "jpg");

            SnapshotResult result = imageProcessor.process(input, "image/jpeg", "test.jpg");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isNotEmpty();
            assertThat(result.getWidth()).isEqualTo(200);
            assertThat(result.getHeight()).isEqualTo(200);
            assertThat(result.getProcessorUsed()).isEqualTo(SnapshotResult.ProcessorType.IMAGE);
        }

        @Test
        @DisplayName("should successfully process a valid PNG image")
        void shouldProcessValidPng() throws Exception {
            BufferedImage testImage = createTestImage(500, 500, Color.RED);
            InputStream input = imageToInputStream(testImage, "png");

            SnapshotResult result = imageProcessor.process(input, "image/png", "test.png");

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getThumbnailData()).isNotEmpty();
        }

        @Test
        @DisplayName("should return failure for corrupted image data")
        void shouldFailForCorruptedImage() {
            InputStream input = new ByteArrayInputStream("not an image".getBytes());

            SnapshotResult result = imageProcessor.process(input, "image/jpeg", "corrupted.jpg");

            assertThat(result.isSuccess()).isFalse();
            assertThat(result.getErrorMessage()).contains("Failed to read image");
        }

        @Test
        @DisplayName("should return failure for empty input stream")
        void shouldFailForEmptyInput() {
            InputStream input = new ByteArrayInputStream(new byte[0]);

            SnapshotResult result = imageProcessor.process(input, "image/jpeg", "empty.jpg");

            assertThat(result.isSuccess()).isFalse();
        }
    }

    @Nested
    @DisplayName("getProcessorType tests")
    class GetProcessorTypeTests {

        @Test
        @DisplayName("should return IMAGE processor type")
        void shouldReturnImageType() {
            assertThat(imageProcessor.getProcessorType()).isEqualTo(SnapshotResult.ProcessorType.IMAGE);
        }
    }

    @Nested
    @DisplayName("getPriority tests")
    class GetPriorityTests {

        @Test
        @DisplayName("should have high priority")
        void shouldHaveHighPriority() {
            assertThat(imageProcessor.getPriority()).isEqualTo(100);
        }
    }

    @Nested
    @DisplayName("getDefaultIcon tests")
    class GetDefaultIconTests {

        @Test
        @DisplayName("should return generated icon when resource not found")
        void shouldReturnGeneratedIcon() {
            byte[] mockIcon = new byte[]{1, 2, 3};
            when(iconGenerator.generateImageIcon()).thenReturn(mockIcon);

            byte[] icon = imageProcessor.getDefaultIcon();

            assertThat(icon).isEqualTo(mockIcon);
        }
    }

    // Helper methods
    private BufferedImage createTestImage(int width, int height, Color color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return image;
    }

    private InputStream imageToInputStream(BufferedImage image, String format) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, format, baos);
        return new ByteArrayInputStream(baos.toByteArray());
    }
}
