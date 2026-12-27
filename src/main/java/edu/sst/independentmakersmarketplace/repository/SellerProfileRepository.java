package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link SellerProfile} persistence and tag/email queries.
 */
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    Optional<SellerProfile> findByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT s FROM SellerProfile s JOIN s.makerCategories t WHERE LOWER(t) = LOWER(:tag) ORDER BY s.id ASC")
    List<SellerProfile> findDistinctByTag(@Param("tag") String tag);
}
