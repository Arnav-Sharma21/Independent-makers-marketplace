package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Request DTO for partial updates (PATCH) of a product listing.
 * Tracks JSON field presence so omitted fields remain unchanged, explicit null on required fields
 * is rejected, and empty tag lists ({@code []}) clear stored tags.
 */
public class ProductPatchRequest {

    @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters after trimming")
    private String name;
    private boolean nameProvided;

    @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "categoryTags must contain at most 10 tags")
    private List<@NotBlank(message = "categoryTags must not contain blank entries")
    @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters after trimming") String> categoryTags;
    private boolean categoryTagsProvided;

    @Positive(message = "sellerId must be a positive integer")
    private Long sellerId;
    private boolean sellerIdProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
        this.nameProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? null : description.trim();
        this.descriptionProvided = true;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        if (categoryTags == null) {
            this.categoryTags = null;
        } else {
            List<String> trimmed = new ArrayList<>(categoryTags.size());
            for (String tag : categoryTags) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            this.categoryTags = trimmed;
        }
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
