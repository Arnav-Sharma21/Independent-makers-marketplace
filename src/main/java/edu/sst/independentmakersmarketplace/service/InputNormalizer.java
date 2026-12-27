package edu.sst.independentmakersmarketplace.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared input normalization and validation helpers used across services.
 */
final class InputNormalizer {

    private InputNormalizer() {
    }

    static String normalizeRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    static String normalizeOptionalDescription(String value) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "description must not be blank; omit it or send null to clear"
            );
        }
        return value.trim();
    }

    static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must not be null or blank");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    static List<String> normalizeTags(List<String> rawTags, String fieldName) {
        if (rawTags == null || rawTags.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must not be null or empty"
            );
        }

        // Deduplicate tags case-insensitively while preserving the first provided casing and order.
        Map<String, String> uniqueByLower = new LinkedHashMap<>();
        for (String rawTag : rawTags) {
            if (rawTag == null || rawTag.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        fieldName + " must not contain null or blank tags"
                );
            }
            String trimmed = rawTag.trim();
            uniqueByLower.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
        }
        return new ArrayList<>(uniqueByLower.values());
    }

    static String normalizeSearchTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag query parameter must not be blank");
        }
        return tag.trim();
    }
}
