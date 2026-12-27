package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partial updates (PATCH) of a seller profile.
 * Tracks whether each JSON field was explicitly provided so omitted fields remain unchanged
 * while explicit null values can be validated or applied deliberately.
 */
public class SellerProfilePatchRequest {

    @Size(max = 120, message = "shopName must be at most 120 characters")
    private String shopName;
    private boolean shopNameProvided;

    @Email(message = "email must be a valid email address")
    @Size(max = 255, message = "email must be at most 255 characters")
    private String email;
    private boolean emailProvided;

    @Size(max = 1000, message = "description must be at most 1000 characters")
    private String description;
    private boolean descriptionProvided;

    private List<@NotBlank(message = "makerCategories must not contain blank entries")
    @Size(max = 80, message = "each category must be at most 80 characters") String> makerCategories;
    private boolean makerCategoriesProvided;

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
        this.shopNameProvided = true;
    }

    public boolean isShopNameProvided() {
        return shopNameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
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

    public List<String> getMakerCategories() {
        return makerCategories;
    }

    public void setMakerCategories(List<String> makerCategories) {
        this.makerCategories = makerCategories;
        this.makerCategoriesProvided = true;
    }

    public boolean isMakerCategoriesProvided() {
        return makerCategoriesProvided;
    }
}
