package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

/**
 * Service layer for managing {@link Product} listings and mapping DTOs.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository, SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        String name = InputNormalizer.normalizeRequiredText(request.name(), "name");
        String description = InputNormalizer.normalizeOptionalDescription(request.description());
        List<String> categoryTags = InputNormalizer.normalizeTags(request.categoryTags(), "categoryTags");
        SellerProfile owner = getExistingOwner(request.sellerId());

        Product product = new Product(name, description, categoryTags, owner);
        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getExistingProduct(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getExistingProduct(id);

        String name = InputNormalizer.normalizeRequiredText(request.name(), "name");
        String description = InputNormalizer.normalizeOptionalDescription(request.description());
        List<String> categoryTags = InputNormalizer.normalizeTags(request.categoryTags(), "categoryTags");
        SellerProfile owner = getExistingOwner(request.sellerId());

        product.setName(name);
        product.setDescription(description);
        product.replaceCategoryTags(categoryTags);
        product.setOwner(owner);

        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        Product product = getExistingProduct(id);

        if (request.isNameProvided()) {
            product.setName(InputNormalizer.normalizeRequiredText(request.getName(), "name"));
        }
        if (request.isDescriptionProvided()) {
            product.setDescription(InputNormalizer.normalizeOptionalDescription(request.getDescription()));
        }
        if (request.isCategoryTagsProvided()) {
            product.replaceCategoryTags(
                    InputNormalizer.normalizeTags(request.getCategoryTags(), "categoryTags")
            );
        }
        if (request.isSellerIdProvided()) {
            if (request.getSellerId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sellerId must not be null");
            }
            product.setOwner(getExistingOwner(request.getSellerId()));
        }

        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String normalizedTag = InputNormalizer.normalizeSearchTag(tag);
        return productRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Seller profile not found with id: " + ownerId
            );
        }
        return productRepository.findByOwner_Id(ownerId)
                .stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(this::toResponse)
                .toList();
    }

    private Product getExistingProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product listing not found with id: " + id
                ));
    }

    private SellerProfile getExistingOwner(Long sellerId) {
        return sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + sellerId
                ));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                List.copyOf(product.getCategoryTags()),
                product.getOwner().getId()
        );
    }
}
