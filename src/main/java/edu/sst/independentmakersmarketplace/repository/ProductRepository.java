package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Product} persistence and tag/owner queries.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT DISTINCT p FROM Product p JOIN p.categoryTags t WHERE LOWER(t) = LOWER(:tag) ORDER BY p.id ASC")
    List<Product> findDistinctByTag(@Param("tag") String tag);

    List<Product> findByOwner_Id(Long ownerId);
}
