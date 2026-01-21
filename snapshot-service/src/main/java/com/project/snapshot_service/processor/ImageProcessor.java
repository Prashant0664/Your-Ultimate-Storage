package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ContentTypeProperties;
import com.project.snapshot_service.config.ThumbnailProperties;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.IconGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Processor for image files using Thumbnailator library.
 * Supports JPEG, PNG, GIF, WebP, BMP formats.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ImageProcessor implements SnapshotProcessor {

    private final ThumbnailProperties thumbnailProperties;
    private final ContentTypeProperties contentTypeProperties;
    private final IconGenerator iconGenerator;

    private static final String DEFAULT_ICON_PATH = "icons/image-icon.png";

    @Override
    public boolean supports(String contentType) {
        if (contentType == null) return false;
        return contentTypeProperties.getImages().stream()
                .anyMatch(type -> contentType.toLowerCase().startsWith(type.toLowerCase()));
    }

    @Override
    public SnapshotResult process(InputStream input, String contentType, String fileName) {
        log.info("Processing image: {}, contentType: {}", fileName, contentType);

        try {
            // Read the original image
            BufferedImage originalImage = ImageIO.read(input);
            if (originalImage == null) {
                log.warn("Failed to read image: {}", fileName);
                return SnapshotResult.failure("Failed to read image - unsupported format or corrupted file",
                        getProcessorType());
            }

            int targetWidth = thumbnailProperties.getWidth();
            int targetHeight = thumbnailProperties.getHeight();

            // Calculate dimensions while preserving aspect ratio
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            log.debug("Original image size: {}x{}", originalWidth, originalHeight);

            // Generate thumbnail with center crop for consistent sizing
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Determine output format
            String outputFormat = thumbnailProperties.getFormat();
            if ("jpeg".equalsIgnoreCase(outputFormat) || "jpg".equalsIgnoreCase(outputFormat)) {
                outputFormat = "jpg";
            }

            // Use Thumbnailator to resize with aspect ratio preservation and center crop
            Thumbnails.of(originalImage)
                    .size(targetWidth, targetHeight)
                    .crop(Positions.CENTER)
                    .outputFormat(outputFormat)
                    .outputQuality(thumbnailProperties.getQuality())
                    .toOutputStream(outputStream);

            byte[] thumbnailData = outputStream.toByteArray();

            log.info("Generated thumbnail for {}: {}x{}, {} bytes",
                    fileName, targetWidth, targetHeight, thumbnailData.length);

            return SnapshotResult.success(
                    thumbnailData,
                    "image/" + outputFormat,
                    targetWidth,
                    targetHeight,
                    getProcessorType()
            );

        } catch (Exception e) {
            log.error("Error processing image {}: {}", fileName, e.getMessage(), e);
            return SnapshotResult.failure("Image processing failed: " + e.getMessage(), getProcessorType());
        }
    }

    @Override
    public byte[] getDefaultIcon() {
        try {
            ClassPathResource resource = new ClassPathResource(DEFAULT_ICON_PATH);
            if (resource.exists()) {
                return resource.getInputStream().readAllBytes();
            }
        } catch (Exception e) {
            log.debug("Icon file not found, using generated icon");
        }
        return iconGenerator.generateImageIcon();
    }

    @Override
    public SnapshotResult.ProcessorType getProcessorType() {
        return SnapshotResult.ProcessorType.IMAGE;
    }

    @Override
    public int getPriority() {
        return 100; // High priority for images
    }
}
