package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MarketplaceRepositoryTest {

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
    }

    @Test
    @Transactional
    void repositoryQueriesPaginateFilterAndCountDistinctly() {
        SellerProfile clay = sellerProfileRepository.saveAndFlush(new SellerProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                List.of("ceramics", "pottery")
        ));
        SellerProfile kiln = sellerProfileRepository.saveAndFlush(new SellerProfile(
                "Kiln Corner",
                "kiln@example.test",
                "Handmade stoneware bowls",
                List.of("ceramics")
        ));

        productRepository.saveAndFlush(new Product(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                List.of("drinkware", "ceramics"),
                clay
        ));
        productRepository.saveAndFlush(new Product(
                "Stoneware bowl",
                "Speckled ceramic serving bowl",
                List.of("tableware", "ceramics"),
                kiln
        ));

        Pageable firstPageOfOne = PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "id"));

        assertThat(sellerProfileRepository.findByEmailIgnoreCase("CLAY@EXAMPLE.TEST")).isPresent();

        Page<SellerProfile> profilePage = sellerProfileRepository.findAll(firstPageOfOne);
        assertThat(profilePage.getTotalElements()).isEqualTo(2);
        assertThat(profilePage.getContent()).hasSize(1);

        Page<SellerProfile> tagProfiles = sellerProfileRepository.findDistinctByTag("CeRaMiCs", firstPageOfOne);
        assertThat(tagProfiles.getTotalElements()).isEqualTo(2);
        assertThat(tagProfiles.getContent()).hasSize(1);
        assertThat(tagProfiles.getContent().getFirst().getId()).isEqualTo(clay.getId());

        Page<Product> tagProducts = productRepository.findDistinctByTag("CERAMICS", firstPageOfOne);
        assertThat(tagProducts.getTotalElements()).isEqualTo(2);
        assertThat(tagProducts.getContent()).hasSize(1);

        Page<Product> ownerProducts = productRepository.findByOwner_Id(clay.getId(), firstPageOfOne);
        assertThat(ownerProducts.getTotalElements()).isEqualTo(1);
        assertThat(ownerProducts.getContent().getFirst().getName()).isEqualTo("Glazed tea mug");
    }
}
