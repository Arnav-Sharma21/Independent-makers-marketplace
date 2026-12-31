package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing seller profile.
 * String values are trimmed in the compact constructor so length constraints apply after trimming.
 */
public record SellerProfileReplaceRequest(
        @NotBlank(message = "shopName is required")
        @Size(min = 2, max = 100, message = "shopName must be between 2 and 100 characters after trimming")
        String shopName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 254, message = "email must be at most 254 characters")
        String email,

        @NotBlank(message = "description is required")
        @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
        String description,

        @NotNull(message = "makerCategories is required")
        @Size(max = 10, message = "makerCategories must contain at most 10 tags")
        List<@NotBlank(message = "makerCategories must not contain blank entries")
        @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters after trimming") String> makerCategories
) {
    public SellerProfileReplaceRequest {
        shopName = shopName == null ? null : shopName.trim();
        email = email == null ? null : email.trim();
        description = description == null ? null : description.trim();
        if (makerCategories != null) {
            List<String> trimmed = new ArrayList<>(makerCategories.size());
            for (String tag : makerCategories) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            makerCategories = trimmed;
        }
    }
}
