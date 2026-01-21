package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ContentTypeProperties;
import com.project.snapshot_service.config.ThumbnailProperties;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.IconGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * Processor for video files.
 *
 * Note: Full FFmpeg integration requires the FFmpeg binary to be installed.
 * This implementation provides a fallback to default video icon when FFmpeg
 * is not available, with infrastructure ready for FFmpeg integration.
 *
 * To enable FFmpeg support:
 * 1. Install FFmpeg in the Docker container
 * 2. Set snapshot.ffmpeg.enabled=true
 * 3. Configure snapshot.ffmpeg.path if not in default location
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class VideoProcessor implements SnapshotProcessor {

    private final ThumbnailProperties thumbnailProperties;
    private final ContentTypeProperties contentTypeProperties;
    private final IconGenerator iconGenerator;

    private static final String DEFAULT_ICON_PATH = "icons/video-icon.png";

    @Value("${snapshot.ffmpeg.enabled:false}")
    private boolean ffmpegEnabled;

    @Value("${snapshot.ffmpeg.path:/usr/bin/ffmpeg}")
    private String ffmpegPath;

    @Value("${snapshot.ffmpeg.frame-time:2}")
    private int frameTimeSeconds;

    @Override
    public boolean supports(String contentType) {
        if (contentType == null) return false;
        return contentTypeProperties.getVideos().stream()
                .anyMatch(type -> contentType.toLowerCase().startsWith(type.toLowerCase()));
    }

    @Override
    public SnapshotResult process(InputStream input, String contentType, String fileName) {
        log.info("Processing video: {}, contentType: {}", fileName, contentType);

        if (!ffmpegEnabled) {
            log.info("FFmpeg not enabled, using default video icon for: {}", fileName);
            return createDefaultIconResult();
        }

        // TODO: Implement FFmpeg-based frame extraction when enabled
        // This would involve:
        // 1. Write input stream to temp file
        // 2. Execute FFmpeg to extract frame at frameTimeSeconds
        // 3. Read the extracted frame
        // 4. Resize using Thumbnailator
        // 5. Clean up temp files

        try {
            return extractFrameWithFfmpeg(input, fileName);
        } catch (Exception e) {
            log.error("FFmpeg processing failed for {}: {}", fileName, e.getMessage(), e);
            return createDefaultIconResult();
        }
    }

    /**
     * Extracts a frame from video using FFmpeg.
     * Placeholder implementation - returns default icon.
     */
    private SnapshotResult extractFrameWithFfmpeg(InputStream input, String fileName) {
        // FFmpeg integration would go here
        // For now, return the default icon
        log.warn("FFmpeg frame extraction not yet implemented, using default icon for: {}", fileName);
        return createDefaultIconResult();
    }

    /**
     * Creates a result using the default video icon.
     */
    private SnapshotResult createDefaultIconResult() {
        byte[] iconData = getDefaultIcon();
        if (iconData.length > 0) {
            return SnapshotResult.success(
                    iconData,
                    "image/png",
                    thumbnailProperties.getWidth(),
                    thumbnailProperties.getHeight(),
                    getProcessorType()
            );
        }
        return SnapshotResult.failure("Video processing not available", getProcessorType());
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
        return iconGenerator.generateVideoIcon();
    }

    @Override
    public SnapshotResult.ProcessorType getProcessorType() {
        return SnapshotResult.ProcessorType.VIDEO;
    }

    @Override
    public int getPriority() {
        return 80; // High priority for videos
    }
}
