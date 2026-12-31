package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Request DTO for partial updates (PATCH) of a seller profile.
 * Tracks JSON field presence so omitted fields remain unchanged, explicit null on required fields
 * is rejected, and empty tag lists ({@code []}) clear stored categories.
 */
public class SellerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "shopName must be between 2 and 100 characters after trimming")
    private String shopName;
    private boolean shopNameProvided;

    @Pattern(regexp = ".+", message = "email must not be blank")
    @Email(message = "email must be a valid email address")
    @Size(max = 254, message = "email must be at most 254 characters")
    private String email;
    private boolean emailProvided;

    @Size(min = 5, max = 1000, message = "description must be between 5 and 1000 characters after trimming")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "makerCategories must contain at most 10 tags")
    private List<@NotBlank(message = "makerCategories must not contain blank entries")
    @Size(min = 1, max = 40, message = "each tag must be between 1 and 40 characters after trimming") String> makerCategories;
    private boolean makerCategoriesProvided;

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName == null ? null : shopName.trim();
        this.shopNameProvided = true;
    }

    public boolean isShopNameProvided() {
        return shopNameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
        this.emailProvided = true;
    }

    public boolean isEmailProvided() {
        return emailProvided;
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

    public List<String> getMakerCategories() {
        return makerCategories;
    }

    public void setMakerCategories(List<String> makerCategories) {
        if (makerCategories == null) {
            this.makerCategories = null;
        } else {
            List<String> trimmed = new ArrayList<>(makerCategories.size());
            for (String tag : makerCategories) {
                trimmed.add(tag == null ? null : tag.trim());
            }
            this.makerCategories = trimmed;
        }
        this.makerCategoriesProvided = true;
    }

    public boolean isMakerCategoriesProvided() {
        return makerCategoriesProvided;
    }
}
