package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partial updates (PATCH) of a product listing.
 * Tracks whether each JSON field was explicitly provided so omitted fields remain unchanged
 * while explicit null values can be validated or applied deliberately.
 */
public class ProductPatchRequest {

    @Size(max = 150, message = "name must be at most 150 characters")
    private String name;
    private boolean nameProvided;

    @Size(max = 1000, message = "description must be at most 1000 characters")
    private String description;
    private boolean descriptionProvided;

    private List<@NotBlank(message = "categoryTags must not contain blank entries")
    @Size(max = 80, message = "each tag must be at most 80 characters") String> categoryTags;
    private boolean categoryTagsProvided;

    @Positive(message = "sellerId must be a positive ID")
    private Long sellerId;
    private boolean sellerIdProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags;
        this.categoryTagsProvided = true;
    }

    public boolean isCategoryTagsProvided() {
        return categoryTagsProvided;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
        this.sellerIdProvided = true;
    }

    public boolean isSellerIdProvided() {
        return sellerIdProvided;
    }
}
