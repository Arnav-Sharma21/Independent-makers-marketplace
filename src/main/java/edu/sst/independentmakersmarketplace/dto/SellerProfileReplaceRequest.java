package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing seller profile.
 */
public record SellerProfileReplaceRequest(
        @NotBlank(message = "shopName is required")
        @Size(max = 120, message = "shopName must be at most 120 characters")
        String shopName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 255, message = "email must be at most 255 characters")
        String email,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        @NotEmpty(message = "makerCategories must contain at least one category")
        List<@NotBlank(message = "makerCategories must not contain blank entries")
        @Size(max = 80, message = "each category must be at most 80 characters") String> makerCategories
) {
}
