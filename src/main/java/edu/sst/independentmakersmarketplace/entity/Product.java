package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * JPA entity representing a product listing owned by a {@link SellerProfile}.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "product_category_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag", nullable = false, length = 40)
    private Set<String> categoryTags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "seller_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_products_seller_profile")
    )
    private SellerProfile owner;

    protected Product() {
    }

    public Product(String name, String description, Collection<String> categoryTags, SellerProfile owner) {
        this.name = name;
        this.description = description;
        this.owner = owner;
        replaceCategoryTags(categoryTags);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getCategoryTags() {
        return Collections.unmodifiableSet(categoryTags);
    }

    public void replaceCategoryTags(Collection<String> tags) {
        this.categoryTags.clear();
        if (tags != null) {
            this.categoryTags.addAll(tags);
        }
    }

    public SellerProfile getOwner() {
        return owner;
    }

    public void setOwner(SellerProfile owner) {
        this.owner = owner;
    }
}
