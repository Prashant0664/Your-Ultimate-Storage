package com.project.snapshot_service.processor;

import com.project.snapshot_service.config.ThumbnailProperties;
import com.project.snapshot_service.dto.SnapshotResult;
import com.project.snapshot_service.util.IconGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Processor for PDF files using Apache PDFBox.
 * Renders the first page as a thumbnail.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PdfProcessor implements SnapshotProcessor {

    private final ThumbnailProperties thumbnailProperties;
    private final IconGenerator iconGenerator;

    private static final String DEFAULT_ICON_PATH = "icons/pdf-icon.png";
    private static final float RENDER_DPI = 72f; // Standard DPI for initial render

    @Override
    public boolean supports(String contentType) {
        if (contentType == null) return false;
        return contentType.toLowerCase().equals("application/pdf");
    }

    @Override
    public SnapshotResult process(InputStream input, String contentType, String fileName) {
        log.info("Processing PDF: {}", fileName);

        PDDocument document = null;
        try {
            // Load the PDF document
            byte[] pdfBytes = input.readAllBytes();
            document = Loader.loadPDF(pdfBytes);

            // Check if document is encrypted/password-protected
            if (document.isEncrypted()) {
                log.warn("PDF is password-protected: {}", fileName);
                return createDefaultIconResult("PDF is password-protected");
            }

            // Check if document has pages
            if (document.getNumberOfPages() == 0) {
                log.warn("PDF has no pages: {}", fileName);
                return createDefaultIconResult("PDF has no pages");
            }

            // Render the first page
            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage pageImage = renderer.renderImageWithDPI(0, RENDER_DPI, ImageType.RGB);

            log.debug("Rendered PDF page: {}x{}", pageImage.getWidth(), pageImage.getHeight());

            // Resize to thumbnail size
            int targetWidth = thumbnailProperties.getWidth();
            int targetHeight = thumbnailProperties.getHeight();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            String outputFormat = thumbnailProperties.getFormat();
            if ("jpeg".equalsIgnoreCase(outputFormat) || "jpg".equalsIgnoreCase(outputFormat)) {
                outputFormat = "jpg";
            }

            Thumbnails.of(pageImage)
                    .size(targetWidth, targetHeight)
                    .crop(Positions.TOP_CENTER) // Crop from top for documents
                    .outputFormat(outputFormat)
                    .outputQuality(thumbnailProperties.getQuality())
                    .toOutputStream(outputStream);

            byte[] thumbnailData = outputStream.toByteArray();

            log.info("Generated PDF thumbnail for {}: {}x{}, {} bytes",
                    fileName, targetWidth, targetHeight, thumbnailData.length);

            return SnapshotResult.success(
                    thumbnailData,
                    "image/" + outputFormat,
                    targetWidth,
                    targetHeight,
                    getProcessorType()
            );

        } catch (Exception e) {
            log.error("Error processing PDF {}: {}", fileName, e.getMessage(), e);

            // Check for common PDF issues
            if (e.getMessage() != null && e.getMessage().contains("encrypted")) {
                return createDefaultIconResult("PDF is encrypted");
            }

            return SnapshotResult.failure("PDF processing failed: " + e.getMessage(), getProcessorType());

        } finally {
            // Always close the document to free resources
            if (document != null) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.warn("Error closing PDF document: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Creates a result using the default PDF icon.
     */
    private SnapshotResult createDefaultIconResult(String reason) {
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
        return SnapshotResult.failure(reason, getProcessorType());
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
        return iconGenerator.generatePdfIcon();
    }

    @Override
    public SnapshotResult.ProcessorType getProcessorType() {
        return SnapshotResult.ProcessorType.PDF;
    }

    @Override
    public int getPriority() {
        return 90; // High priority for PDFs
    }
}
