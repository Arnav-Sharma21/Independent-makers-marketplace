package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for managing {@link Product} listings, pagination, and DTO mapping.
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
        String name = InputNormalizer.normalizeRequiredText(request.name(), "name", 2, 100);
        String description = InputNormalizer.normalizeRequiredText(request.description(), "description", 5, 1000);
        List<String> categoryTags = InputNormalizer.normalizeTags(request.categoryTags(), "categoryTags");
        SellerProfile owner = getExistingOwner(request.sellerId());

        Product product = new Product(name, description, categoryTags, owner);
        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size) {
        Pageable pageable = InputNormalizer.buildPageable(page, size);
        return toPageResponse(productRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getExistingProduct(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = getExistingProduct(id);

        String name = InputNormalizer.normalizeRequiredText(request.name(), "name", 2, 100);
        String description = InputNormalizer.normalizeRequiredText(request.description(), "description", 5, 1000);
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
            throw new InvalidRequestException("Request body is required");
        }

        Product product = getExistingProduct(id);

        if (request.isNameProvided()) {
            product.setName(InputNormalizer.normalizeRequiredText(request.getName(), "name", 2, 100));
        }
        if (request.isDescriptionProvided()) {
            product.setDescription(InputNormalizer.normalizeRequiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.isCategoryTagsProvided()) {
            product.replaceCategoryTags(
                    InputNormalizer.normalizeTags(request.getCategoryTags(), "categoryTags")
            );
        }
        if (request.isSellerIdProvided()) {
            if (request.getSellerId() == null) {
                throw new InvalidRequestException("sellerId must not be null");
            }
            if (request.getSellerId() <= 0) {
                throw new InvalidRequestException("sellerId must be a positive integer");
            }
            product.setOwner(getExistingOwner(request.getSellerId()));
        }

        return toResponse(productRepository.saveAndFlush(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = InputNormalizer.normalizeSearchTag(tag);
        Pageable pageable = InputNormalizer.buildPageable(page, size);
        return toPageResponse(productRepository.findDistinctByTag(normalizedTag, pageable));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new SellerProfileNotFoundException("Seller profile not found with id: " + ownerId);
        }
        Pageable pageable = InputNormalizer.buildPageable(page, size);
        return toPageResponse(productRepository.findByOwner_Id(ownerId, pageable));
    }

    private Product getExistingProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product listing not found with id: " + id
                ));
    }

    private SellerProfile getExistingOwner(Long sellerId) {
        return sellerProfileRepository.findById(sellerId)
                .orElseThrow(() -> new SellerProfileNotFoundException(
                        "Seller profile not found with id: " + sellerId
                ));
    }

    private ProductPageResponse toPageResponse(Page<Product> resultPage) {
        List<ProductResponse> content = resultPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = resultPage.getTotalElements() == 0;
        return new ProductPageResponse(
                content,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages(),
                noMatches || resultPage.isFirst(),
                noMatches || resultPage.isLast()
        );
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
