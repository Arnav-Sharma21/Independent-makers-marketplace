package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for managing {@link SellerProfile} records, pagination, and DTO mapping.
 */
@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String shopName = InputNormalizer.normalizeRequiredText(request.shopName(), "shopName", 2, 100);
        String email = InputNormalizer.normalizeEmail(request.email());
        String description = InputNormalizer.normalizeRequiredText(request.description(), "description", 5, 1000);
        List<String> categories = InputNormalizer.normalizeTags(request.makerCategories(), "makerCategories");

        ensureEmailAvailable(email, null);

        SellerProfile profile = new SellerProfile(shopName, email, description, categories);
        return toResponse(saveWithConflictGuard(profile));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = InputNormalizer.buildPageable(page, size);
        return toPageResponse(sellerProfileRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getExistingProfile(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getExistingProfile(id);

        String shopName = InputNormalizer.normalizeRequiredText(request.shopName(), "shopName", 2, 100);
        String email = InputNormalizer.normalizeEmail(request.email());
        String description = InputNormalizer.normalizeRequiredText(request.description(), "description", 5, 1000);
        List<String> categories = InputNormalizer.normalizeTags(request.makerCategories(), "makerCategories");

        ensureEmailAvailable(email, id);

        profile.setShopName(shopName);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.replaceMakerCategories(categories);

        return toResponse(saveWithConflictGuard(profile));
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body is required");
        }

        SellerProfile profile = getExistingProfile(id);

        if (request.isShopNameProvided()) {
            profile.setShopName(InputNormalizer.normalizeRequiredText(request.getShopName(), "shopName", 2, 100));
        }
        if (request.isEmailProvided()) {
            String email = InputNormalizer.normalizeEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.isDescriptionProvided()) {
            profile.setDescription(InputNormalizer.normalizeRequiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.isMakerCategoriesProvided()) {
            profile.replaceMakerCategories(
                    InputNormalizer.normalizeTags(request.getMakerCategories(), "makerCategories")
            );
        }

        return toResponse(saveWithConflictGuard(profile));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = InputNormalizer.normalizeSearchTag(tag);
        Pageable pageable = InputNormalizer.buildPageable(page, size);
        return toPageResponse(sellerProfileRepository.findDistinctByTag(normalizedTag, pageable));
    }

    private SellerProfile getExistingProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new SellerProfileNotFoundException(
                        "Seller profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        sellerProfileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new DuplicateSellerProfileEmailException(
                        "A seller profile with email '" + email + "' already exists"
                );
            }
        });
    }

    private SellerProfile saveWithConflictGuard(SellerProfile profile) {
        try {
            return sellerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSellerProfileEmailException(
                    "A seller profile with this contact email already exists",
                    ex
            );
        }
    }

    private SellerProfilePageResponse toPageResponse(Page<SellerProfile> resultPage) {
        List<SellerProfileResponse> content = resultPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();
        boolean noMatches = resultPage.getTotalElements() == 0;
        return new SellerProfilePageResponse(
                content,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages(),
                noMatches || resultPage.isFirst(),
                noMatches || resultPage.isLast()
        );
    }

    private SellerProfileResponse toResponse(SellerProfile profile) {
        return new SellerProfileResponse(
                profile.getId(),
                profile.getShopName(),
                profile.getEmail(),
                profile.getDescription(),
                List.copyOf(profile.getMakerCategories())
        );
    }
}
