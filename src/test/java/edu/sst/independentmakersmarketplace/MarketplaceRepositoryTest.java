package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
    void repositoryQueriesMatchCaseInsensitivelyAndDistinctly() {
        SellerProfile clay = sellerProfileRepository.saveAndFlush(new SellerProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                List.of("ceramics", "pottery")
        ));

        productRepository.saveAndFlush(new Product(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                List.of("drinkware", "ceramics"),
                clay
        ));

        assertThat(sellerProfileRepository.findByEmailIgnoreCase("CLAY@EXAMPLE.TEST")).isPresent();
        assertThat(sellerProfileRepository.findDistinctByTag("CeRaMiCs")).hasSize(1);
        assertThat(productRepository.findDistinctByTag("DRINKWARE")).hasSize(1);
        assertThat(productRepository.findByOwner_Id(clay.getId())).hasSize(1);
    }
}
