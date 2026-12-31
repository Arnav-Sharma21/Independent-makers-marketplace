package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared input normalization and validation helpers used across services.
 */
final class InputNormalizer {

    static final int MAX_TAGS = 10;
    static final int MAX_TAG_LENGTH = 40;
    static final int MAX_EMAIL_LENGTH = 254;
    static final int MAX_PAGE_SIZE = 100;

    private InputNormalizer() {
    }

    static String normalizeRequiredText(String value, String fieldName, int minLength, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName + " must not be null or blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            throw new InvalidRequestException(
                    fieldName + " must be between " + minLength + " and " + maxLength + " characters after trimming"
            );
        }
        return trimmed;
    }

    static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidRequestException("email must not be null or blank");
        }
        String trimmed = email.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() > MAX_EMAIL_LENGTH) {
            throw new InvalidRequestException("email must be at most " + MAX_EMAIL_LENGTH + " characters");
        }
        return trimmed;
    }

    static List<String> normalizeTags(List<String> rawTags, String fieldName) {
        if (rawTags == null) {
            throw new InvalidRequestException(fieldName + " must not be null");
        }
        if (rawTags.size() > MAX_TAGS) {
            throw new InvalidRequestException(fieldName + " must contain at most " + MAX_TAGS + " tags");
        }

        // Deduplicate tags case-insensitively while preserving the first provided casing and order.
        Map<String, String> uniqueByLower = new LinkedHashMap<>();
        for (String rawTag : rawTags) {
            if (rawTag == null || rawTag.isBlank()) {
                throw new InvalidRequestException(fieldName + " must not contain null or blank tags");
            }
            String trimmed = rawTag.trim();
            if (trimmed.length() > MAX_TAG_LENGTH) {
                throw new InvalidRequestException(
                        fieldName + " tags must be between 1 and " + MAX_TAG_LENGTH + " characters after trimming"
                );
            }
            uniqueByLower.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        return new ArrayList<>(uniqueByLower.values());
    }

    static String normalizeSearchTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new InvalidRequestException("tag query parameter must not be blank");
        }
        String trimmed = tag.trim();
        if (trimmed.length() > MAX_TAG_LENGTH) {
            throw new InvalidRequestException(
                    "tag query parameter must be between 1 and " + MAX_TAG_LENGTH + " characters after trimming"
            );
        }
        return trimmed;
    }

    static Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}
