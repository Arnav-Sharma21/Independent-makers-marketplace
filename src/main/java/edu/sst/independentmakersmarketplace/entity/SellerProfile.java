package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing an independent maker's storefront profile.
 */
@Entity
@Table(
        name = "seller_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_seller_profiles_email", columnNames = "email")
)
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_name", nullable = false, length = 100)
    private String shopName;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "seller_profile_categories", joinColumns = @JoinColumn(name = "seller_profile_id"))
    @Column(name = "category", nullable = false, length = 40)
    private Set<String> makerCategories = new LinkedHashSet<>();

    protected SellerProfile() {
    }

    public SellerProfile(String shopName, String email, String description, Collection<String> makerCategories) {
        this.shopName = shopName;
        this.email = email;
        this.description = description;
        replaceMakerCategories(makerCategories);
    }

    public Long getId() {
        return id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getMakerCategories() {
        return Collections.unmodifiableSet(makerCategories);
    }

    public void replaceMakerCategories(Collection<String> categories) {
        this.makerCategories.clear();
        if (categories != null) {
            this.makerCategories.addAll(categories);
        }
    }
}
