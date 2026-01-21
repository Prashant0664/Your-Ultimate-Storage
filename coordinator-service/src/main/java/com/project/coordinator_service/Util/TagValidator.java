package com.project.coordinator_service.Util;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Utility class for validating and normalizing file tags.
 */
public final class TagValidator {

  /**
   * Maximum number of tags allowed per file.
   */
  public static final int MAX_TAGS_PER_FILE = 10;

  /**
   * Maximum length of a single tag.
   */
  public static final int MAX_TAG_LENGTH = 20;

  /**
   * Minimum length of a single tag.
   */
  public static final int MIN_TAG_LENGTH = 1;

  /**
   * Pattern for valid tag characters: alphanumeric, hyphens, underscores.
   */
  private static final Pattern VALID_TAG_PATTERN = Pattern.compile("^[a-z0-9_-]+$");

  private TagValidator() {
    // Utility class - prevent instantiation
  }

  /**
   * Validate and normalize a list of tags.
   * <p>
   * Normalization includes:
   * - Trimming whitespace
   * - Converting to lowercase
   * - Removing empty/null tags
   * - Removing duplicates
   * - Limiting to MAX_TAGS_PER_FILE
   * - Truncating tags longer than MAX_TAG_LENGTH
   *
   * @param tags List of raw tag strings
   * @return List of validated and normalized tags
   */
  public static List<String> validateAndNormalize(List<String> tags) {
    if (tags == null || tags.isEmpty()) {
      return Collections.emptyList();
    }

    return tags.stream()
        .filter(Objects::nonNull)
        .map(String::trim)
        .map(String::toLowerCase)
        .map(TagValidator::sanitize)
        .filter(TagValidator::isValidTag)
        .distinct()
        .limit(MAX_TAGS_PER_FILE)
        .collect(Collectors.toList());
  }

  /**
   * Sanitize a tag by removing invalid characters.
   *
   * @param tag Raw tag string
   * @return Sanitized tag with only valid characters
   */
  public static String sanitize(String tag) {
    if (tag == null) {
      return "";
    }
    // Remove any character that's not alphanumeric, hyphen, or underscore
    String sanitized = tag.replaceAll("[^a-z0-9_-]", "");
    // Truncate if too long
    if (sanitized.length() > MAX_TAG_LENGTH) {
      sanitized = sanitized.substring(0, MAX_TAG_LENGTH);
    }
    return sanitized;
  }

  /**
   * Check if a tag is valid.
   *
   * @param tag Tag string to validate
   * @return true if valid, false otherwise
   */
  public static boolean isValidTag(String tag) {
    if (tag == null || tag.isEmpty()) {
      return false;
    }
    if (tag.length() < MIN_TAG_LENGTH || tag.length() > MAX_TAG_LENGTH) {
      return false;
    }
    return VALID_TAG_PATTERN.matcher(tag).matches();
  }

  /**
   * Validate that a list of tags doesn't exceed the maximum allowed.
   *
   * @param tags List of tags
   * @return true if valid count, false if exceeds limit
   */
  public static boolean isValidTagCount(List<String> tags) {
    return tags == null || tags.size() <= MAX_TAGS_PER_FILE;
  }

  /**
   * Get validation error message for tags.
   *
   * @param tags List of tags to validate
   * @return Error message if invalid, null if valid
   */
  public static String getValidationError(List<String> tags) {
    if (tags == null) {
      return null;
    }

    if (tags.size() > MAX_TAGS_PER_FILE) {
      return "Maximum " + MAX_TAGS_PER_FILE + " tags allowed per file";
    }

    for (String tag : tags) {
      if (tag == null || tag.trim().isEmpty()) {
        continue; // Will be filtered out during normalization
      }
      String normalized = tag.trim().toLowerCase();
      if (normalized.length() > MAX_TAG_LENGTH) {
        return "Tag '" + tag + "' exceeds maximum length of " + MAX_TAG_LENGTH + " characters";
      }
      if (!VALID_TAG_PATTERN.matcher(sanitize(normalized)).matches()) {
        return "Tag '" + tag + "' contains invalid characters. Only letters, numbers, hyphens, and underscores are allowed";
      }
    }

    return null;
  }
}
