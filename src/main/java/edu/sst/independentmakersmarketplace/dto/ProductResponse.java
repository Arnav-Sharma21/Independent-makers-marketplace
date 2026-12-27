package edu.sst.independentmakersmarketplace.dto;

import java.util.List;

/**
 * Response DTO representing a product listing returned by the API.
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        List<String> categoryTags,
        Long sellerId
) {
}
