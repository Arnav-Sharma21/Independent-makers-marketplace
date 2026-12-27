package edu.sst.independentmakersmarketplace.dto;

import java.util.List;

/**
 * Response DTO representing a seller profile returned by the API.
 */
public record SellerProfileResponse(
        Long id,
        String shopName,
        String email,
        String description,
        List<String> makerCategories
) {
}
