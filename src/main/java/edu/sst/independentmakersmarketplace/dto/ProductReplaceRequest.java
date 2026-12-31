package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing product listing.
 * String values are trimmed in the compact constructor so length constraints apply after trimming.
 */
public record ProductReplaceRequest(
        @NotBlank(message = "name is required")
        @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters after trimming")
        String name,

        @NotBlank(message = "description is required")
        @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
        String description,

        @NotNull(message = "categoryTags is required")
        @Size(max = 10, message = "categoryTags must contain at most 10 tags")
        List<@NotBlank(message = "categoryTags must not contain blank entries")
        @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters after trimming") String> categoryTags,

        @NotNull(message = "sellerId is required")
        @Positive(message = "sellerId must be a positive integer")
        Long sellerId
) {
    public ProductReplaceRequest {
        name = name == null ? null : name.trim();
        description = description == null ? null : description.trim();
        if (categoryTags != null) {
            List<String> trimmed = new ArrayList<>(categoryTags.size());
            for (String tag : categoryTags) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            categoryTags = trimmed;
        }
    }
}
