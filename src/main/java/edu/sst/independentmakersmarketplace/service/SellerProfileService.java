package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service layer for managing {@link SellerProfile} records and mapping DTOs.
 */
@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String shopName = InputNormalizer.normalizeRequiredText(request.shopName(), "shopName");
        String email = InputNormalizer.normalizeEmail(request.email());
        String description = InputNormalizer.normalizeOptionalDescription(request.description());
        List<String> categories = InputNormalizer.normalizeTags(request.makerCategories(), "makerCategories");

        ensureEmailAvailable(email, null);

        SellerProfile profile = new SellerProfile(shopName, email, description, categories);
        return toResponse(saveWithConflictGuard(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(getExistingProfile(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getExistingProfile(id);

        String shopName = InputNormalizer.normalizeRequiredText(request.shopName(), "shopName");
        String email = InputNormalizer.normalizeEmail(request.email());
        String description = InputNormalizer.normalizeOptionalDescription(request.description());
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }

        SellerProfile profile = getExistingProfile(id);

        if (request.isShopNameProvided()) {
            profile.setShopName(InputNormalizer.normalizeRequiredText(request.getShopName(), "shopName"));
        }
        if (request.isEmailProvided()) {
            String email = InputNormalizer.normalizeEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.isDescriptionProvided()) {
            profile.setDescription(InputNormalizer.normalizeOptionalDescription(request.getDescription()));
        }
        if (request.isMakerCategoriesProvided()) {
            profile.replaceMakerCategories(
                    InputNormalizer.normalizeTags(request.getMakerCategories(), "makerCategories")
            );
        }

        return toResponse(saveWithConflictGuard(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String normalizedTag = InputNormalizer.normalizeSearchTag(tag);
        return sellerProfileRepository.findDistinctByTag(normalizedTag)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private SellerProfile getExistingProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seller profile not found with id: " + id
                ));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        sellerProfileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentProfileId == null || !existing.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A seller profile with email '" + email + "' already exists"
                );
            }
        });
    }

    private SellerProfile saveWithConflictGuard(SellerProfile profile) {
        try {
            return sellerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A seller profile with this contact email already exists",
                    ex
            );
        }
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
