package com.project.snapshot_service.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

/**
 * Utility class for generating placeholder icons programmatically.
 * Used when icon files are not available in resources.
 */
@Component
@Slf4j
public class IconGenerator {

    private static final int ICON_SIZE = 200;
    private static final int CORNER_RADIUS = 20;

    /**
     * Generates a placeholder icon with text and color.
     *
     * @param text  short text to display (e.g., "PDF", "ZIP")
     * @param color background color
     * @return PNG image bytes
     */
    public byte[] generateIcon(String text, Color color) {
        try {
            BufferedImage image = new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();

            // Enable anti-aliasing
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Draw rounded rectangle background
            g2d.setColor(color);
            g2d.fill(new RoundRectangle2D.Float(0, 0, ICON_SIZE, ICON_SIZE, CORNER_RADIUS, CORNER_RADIUS));

            // Draw border
            g2d.setColor(darken(color, 0.2f));
            g2d.setStroke(new BasicStroke(3));
            g2d.draw(new RoundRectangle2D.Float(1, 1, ICON_SIZE - 3, ICON_SIZE - 3, CORNER_RADIUS, CORNER_RADIUS));

            // Draw text
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 48));

            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textHeight = fm.getAscent();
            int x = (ICON_SIZE - textWidth) / 2;
            int y = (ICON_SIZE + textHeight) / 2 - 5;

            g2d.drawString(text, x, y);

            g2d.dispose();

            // Convert to PNG bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Failed to generate icon: {}", e.getMessage());
            return new byte[0];
        }
    }

    /**
     * Generates a file icon with extension.
     */
    public byte[] generateFileIcon(String extension) {
        Color color = getColorForExtension(extension);
        String text = extension.toUpperCase();
        if (text.length() > 4) {
            text = text.substring(0, 4);
        }
        return generateIcon(text, color);
    }

    /**
     * Pre-defined icon generators for common types.
     */
    public byte[] generateImageIcon() {
        return generateIcon("IMG", new Color(76, 175, 80)); // Green
    }

    public byte[] generatePdfIcon() {
        return generateIcon("PDF", new Color(244, 67, 54)); // Red
    }

    public byte[] generateVideoIcon() {
        return generateIcon("VID", new Color(156, 39, 176)); // Purple
    }

    public byte[] generateAudioIcon() {
        return generateIcon("AUD", new Color(255, 152, 0)); // Orange
    }

    public byte[] generateArchiveIcon() {
        return generateIcon("ZIP", new Color(121, 85, 72)); // Brown
    }

    public byte[] generateCodeIcon() {
        return generateIcon("</>", new Color(33, 150, 243)); // Blue
    }

    public byte[] generateDocumentIcon() {
        return generateIcon("DOC", new Color(25, 118, 210)); // Dark Blue
    }

    public byte[] generateSpreadsheetIcon() {
        return generateIcon("XLS", new Color(56, 142, 60)); // Dark Green
    }

    public byte[] generatePresentationIcon() {
        return generateIcon("PPT", new Color(211, 84, 0)); // Dark Orange
    }

    public byte[] generateTextIcon() {
        return generateIcon("TXT", new Color(96, 125, 139)); // Blue Grey
    }

    public byte[] generateExecutableIcon() {
        return generateIcon("EXE", new Color(69, 90, 100)); // Dark Blue Grey
    }

    public byte[] generateDefaultIcon() {
        return generateIcon("FILE", new Color(158, 158, 158)); // Grey
    }

    /**
     * Gets a color based on file extension.
     */
    private Color getColorForExtension(String extension) {
        if (extension == null) return new Color(158, 158, 158);

        return switch (extension.toLowerCase()) {
            case "pdf" -> new Color(244, 67, 54);
            case "jpg", "jpeg", "png", "gif", "webp", "bmp" -> new Color(76, 175, 80);
            case "mp4", "mov", "avi", "mkv", "webm" -> new Color(156, 39, 176);
            case "mp3", "wav", "flac", "aac", "ogg" -> new Color(255, 152, 0);
            case "zip", "rar", "7z", "tar", "gz" -> new Color(121, 85, 72);
            case "java", "js", "py", "ts", "go", "rs", "cpp", "c" -> new Color(33, 150, 243);
            case "doc", "docx" -> new Color(25, 118, 210);
            case "xls", "xlsx", "csv" -> new Color(56, 142, 60);
            case "ppt", "pptx" -> new Color(211, 84, 0);
            case "txt", "md", "log" -> new Color(96, 125, 139);
            case "exe", "msi", "app", "dmg" -> new Color(69, 90, 100);
            default -> new Color(158, 158, 158);
        };
    }

    /**
     * Darkens a color by a factor.
     */
    private Color darken(Color color, float factor) {
        return new Color(
                Math.max(0, (int) (color.getRed() * (1 - factor))),
                Math.max(0, (int) (color.getGreen() * (1 - factor))),
                Math.max(0, (int) (color.getBlue() * (1 - factor))),
                color.getAlpha()
        );
    }
}
