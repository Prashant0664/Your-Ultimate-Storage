package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ThumbnailProperties;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.IconGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Map;

/**
 * Default processor for unsupported file types.
 * Returns appropriate icons based on file type/extension.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DefaultProcessor implements SnapshotProcessor {

    private final ThumbnailProperties thumbnailProperties;
    private final IconGenerator iconGenerator;

    private static final String DEFAULT_ICON_PATH = "icons/file-icon.png";

    // Mapping of content type prefixes/patterns to icon files
    private static final Map<String, String> ICON_MAPPINGS = Map.ofEntries(
            // Archives
            Map.entry("application/zip", "icons/archive-icon.png"),
            Map.entry("application/x-rar", "icons/archive-icon.png"),
            Map.entry("application/x-7z", "icons/archive-icon.png"),
            Map.entry("application/x-tar", "icons/archive-icon.png"),
            Map.entry("application/gzip", "icons/archive-icon.png"),

            // Code files
            Map.entry("text/x-java", "icons/code-icon.png"),
            Map.entry("text/javascript", "icons/code-icon.png"),
            Map.entry("application/javascript", "icons/code-icon.png"),
            Map.entry("text/x-python", "icons/code-icon.png"),
            Map.entry("text/html", "icons/code-icon.png"),
            Map.entry("text/css", "icons/code-icon.png"),
            Map.entry("application/json", "icons/code-icon.png"),
            Map.entry("application/xml", "icons/code-icon.png"),

            // Documents
            Map.entry("application/msword", "icons/document-icon.png"),
            Map.entry("application/vnd.openxmlformats-officedocument.wordprocessingml", "icons/document-icon.png"),
            Map.entry("application/vnd.ms-excel", "icons/spreadsheet-icon.png"),
            Map.entry("application/vnd.openxmlformats-officedocument.spreadsheetml", "icons/spreadsheet-icon.png"),
            Map.entry("application/vnd.ms-powerpoint", "icons/presentation-icon.png"),
            Map.entry("application/vnd.openxmlformats-officedocument.presentationml", "icons/presentation-icon.png"),

            // Text
            Map.entry("text/plain", "icons/text-icon.png"),
            Map.entry("text/markdown", "icons/text-icon.png"),
            Map.entry("text/csv", "icons/spreadsheet-icon.png"),

            // Audio
            Map.entry("audio/", "icons/audio-icon.png"),

            // Executables
            Map.entry("application/x-executable", "icons/executable-icon.png"),
            Map.entry("application/x-msdownload", "icons/executable-icon.png"),
            Map.entry("application/octet-stream", "icons/file-icon.png")
    );

    @Override
    public boolean supports(String contentType) {
        // Default processor supports everything as a fallback
        return true;
    }

    @Override
    public SnapshotResult process(InputStream input, String contentType, String fileName) {
        log.info("Using default processor for: {}, contentType: {}", fileName, contentType);

        // Find the appropriate icon for this content type
        String iconPath = findIconPath(contentType, fileName);
        byte[] iconData = loadIcon(iconPath);

        if (iconData.length > 0) {
            return SnapshotResult.success(
                    iconData,
                    "image/png",
                    thumbnailProperties.getWidth(),
                    thumbnailProperties.getHeight(),
                    getProcessorType()
            );
        }

        return SnapshotResult.failure("No icon available for content type: " + contentType, getProcessorType());
    }

    /**
     * Finds the appropriate icon path based on content type or file extension.
     */
    private String findIconPath(String contentType, String fileName) {
        if (contentType != null) {
            String lowerContentType = contentType.toLowerCase();

            // Check exact matches first
            for (Map.Entry<String, String> entry : ICON_MAPPINGS.entrySet()) {
                if (lowerContentType.startsWith(entry.getKey())) {
                    return entry.getValue();
                }
            }
        }

        // Fallback: check file extension
        if (fileName != null && fileName.contains(".")) {
            String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            return getIconByExtension(extension);
        }

        return DEFAULT_ICON_PATH;
    }

    /**
     * Maps file extensions to icons.
     */
    private String getIconByExtension(String extension) {
        return switch (extension) {
            // Archives
            case "zip", "rar", "7z", "tar", "gz", "bz2" -> "icons/archive-icon.png";

            // Code
            case "java", "js", "ts", "py", "rb", "go", "rs", "cpp", "c", "h", "cs", "php", "swift", "kt" ->
                    "icons/code-icon.png";
            case "html", "htm", "css", "scss", "less" -> "icons/code-icon.png";
            case "json", "xml", "yaml", "yml", "toml" -> "icons/code-icon.png";

            // Documents
            case "doc", "docx", "odt", "rtf" -> "icons/document-icon.png";
            case "xls", "xlsx", "ods", "csv" -> "icons/spreadsheet-icon.png";
            case "ppt", "pptx", "odp" -> "icons/presentation-icon.png";
            case "txt", "md", "log" -> "icons/text-icon.png";

            // Audio
            case "mp3", "wav", "flac", "aac", "ogg", "m4a" -> "icons/audio-icon.png";

            // Executables
            case "exe", "msi", "app", "dmg", "deb", "rpm" -> "icons/executable-icon.png";

            default -> DEFAULT_ICON_PATH;
        };
    }

    /**
     * Loads an icon from classpath resources, with fallback to generated icons.
     */
    private byte[] loadIcon(String iconPath) {
        try {
            ClassPathResource resource = new ClassPathResource(iconPath);
            if (resource.exists()) {
                return resource.getInputStream().readAllBytes();
            }
        } catch (Exception e) {
            log.debug("Icon not found in resources {}: {}", iconPath, e.getMessage());
        }

        // Fallback to generated icons
        return generateIconForPath(iconPath);
    }

    /**
     * Generates an icon based on the icon path.
     */
    private byte[] generateIconForPath(String iconPath) {
        if (iconPath == null) {
            return iconGenerator.generateDefaultIcon();
        }

        return switch (iconPath) {
            case "icons/image-icon.png" -> iconGenerator.generateImageIcon();
            case "icons/pdf-icon.png" -> iconGenerator.generatePdfIcon();
            case "icons/video-icon.png" -> iconGenerator.generateVideoIcon();
            case "icons/audio-icon.png" -> iconGenerator.generateAudioIcon();
            case "icons/archive-icon.png" -> iconGenerator.generateArchiveIcon();
            case "icons/code-icon.png" -> iconGenerator.generateCodeIcon();
            case "icons/document-icon.png" -> iconGenerator.generateDocumentIcon();
            case "icons/spreadsheet-icon.png" -> iconGenerator.generateSpreadsheetIcon();
            case "icons/presentation-icon.png" -> iconGenerator.generatePresentationIcon();
            case "icons/text-icon.png" -> iconGenerator.generateTextIcon();
            case "icons/executable-icon.png" -> iconGenerator.generateExecutableIcon();
            default -> iconGenerator.generateDefaultIcon();
        };
    }

    @Override
    public byte[] getDefaultIcon() {
        return loadIcon(DEFAULT_ICON_PATH);
    }

    @Override
    public SnapshotResult.ProcessorType getProcessorType() {
        return SnapshotResult.ProcessorType.DEFAULT;
    }

    @Override
    public int getPriority() {
        return 0; // Lowest priority - used as fallback
    }
}
