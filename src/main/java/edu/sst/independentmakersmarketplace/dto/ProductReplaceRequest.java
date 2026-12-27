package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing product listing.
 */
public record ProductReplaceRequest(
        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must be at most 150 characters")
        String name,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        @NotEmpty(message = "categoryTags must contain at least one tag")
        List<@NotBlank(message = "categoryTags must not contain blank entries")
        @Size(max = 80, message = "each tag must be at most 80 characters") String> categoryTags,

        @NotNull(message = "sellerId is required")
        @Positive(message = "sellerId must be a positive ID")
        Long sellerId
) {
}
