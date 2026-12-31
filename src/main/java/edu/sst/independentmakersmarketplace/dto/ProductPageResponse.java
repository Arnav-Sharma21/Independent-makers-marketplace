package edu.sst.independentmakersmarketplace.dto;

import java.util.List;

/**
 * Paginated response DTO wrapping {@link ProductResponse} records.
 */
public record ProductPageResponse(
        List<ProductResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
