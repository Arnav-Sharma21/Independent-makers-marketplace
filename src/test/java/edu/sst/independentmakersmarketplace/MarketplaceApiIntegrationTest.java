package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MarketplaceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SellerProfileRepository sellerProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
        sellerProfileRepository.deleteAll();
    }

    @Test
    void sampleWalkthroughAndCaseInsensitiveDistinctTagSearch() throws Exception {
        long clayId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\"]"
        );

        long mugId = createListing(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                "[\"drinkware\"]",
                clayId
        );

        mockMvc.perform(get("/api/profiles/search").param("tag", "CERAMICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) clayId)))
                .andExpect(jsonPath("$[0].shopName", is("Clay Studio")))
                .andExpect(jsonPath("$[0].email", is("clay@example.test")))
                .andExpect(jsonPath("$[0].description", is("Makes ceramic kitchenware")))
                .andExpect(jsonPath("$[0].makerCategories", contains("ceramics")));

        // Partial substring must not match complete-tag search
        mockMvc.perform(get("/api/profiles/search").param("tag", "ceramic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "DrinkWare"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) mugId)))
                .andExpect(jsonPath("$[0].name", is("Glazed tea mug")))
                .andExpect(jsonPath("$[0].sellerId", is((int) clayId)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", clayId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) mugId)))
                .andExpect(jsonPath("$[0].name", is("Glazed tea mug")))
                .andExpect(jsonPath("$[0].sellerId", is((int) clayId)));
    }

    @Test
    void emptyListsAndNoMatchSearchesReturnEmptyArrays() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "glassblowing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/listings/search").param("tag", "glassblowing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        long ownerWithNoListings = createProfile(
                "Woodwork Bench",
                "wood@example.test",
                "Turned walnut bowls",
                "[\"woodwork\"]"
        );

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerWithNoListings))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void putReplacesFullStateAndPreservesIdWhilePatchPreservesOmittedFields() throws Exception {
        long sellerOneId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\", \"tableware\"]"
        );
        long sellerTwoId = createProfile(
                "Loom Craft",
                "loom@example.test",
                "Woven textiles",
                "[\"textiles\"]"
        );
        long listingId = createListing(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                "[\"drinkware\", \"ceramics\"]",
                sellerOneId
        );

        // PUT on profile preserves generated ID and replaces full editable state (even keeping its own email)
        mockMvc.perform(put("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay & Kiln Studio",
                                  "email": "Clay@Example.test",
                                  "description": "Wheel-thrown stoneware",
                                  "makerCategories": ["ceramics", "pottery"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) sellerOneId)))
                .andExpect(jsonPath("$.shopName", is("Clay & Kiln Studio")))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.description", is("Wheel-thrown stoneware")))
                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("ceramics", "pottery")));

        // PATCH one field preserves all other fields
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Kiln House"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) sellerOneId)))
                .andExpect(jsonPath("$.shopName", is("Kiln House")))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.description", is("Wheel-thrown stoneware")))
                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("ceramics", "pottery")));

        // PATCH explicit null on optional description clears it while preserving other fields
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Kiln House")))
                .andExpect(jsonPath("$.description", nullValue()));

        // PATCH explicit null on required field returns 400 and preserves existing record
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/{id}", sellerOneId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Kiln House")));

        // PUT on listing replaces full state and reassigns owner
        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Indigo Stoneware Mug",
                                  "description": "Speckled cobalt glaze",
                                  "categoryTags": ["drinkware"],
                                  "sellerId": %d
                                }
                                """.formatted(sellerTwoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) listingId)))
                .andExpect(jsonPath("$.name", is("Indigo Stoneware Mug")))
                .andExpect(jsonPath("$.sellerId", is((int) sellerTwoId)));

        // PATCH on listing updates only name and preserves description, tags, and sellerId
        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Cobalt Tea Mug"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) listingId)))
                .andExpect(jsonPath("$.name", is("Cobalt Tea Mug")))
                .andExpect(jsonPath("$.description", is("Speckled cobalt glaze")))
                .andExpect(jsonPath("$.categoryTags", contains("drinkware")))
                .andExpect(jsonPath("$.sellerId", is((int) sellerTwoId)));

        // PATCH explicit null on listing description clears it; explicit null on sellerId returns 400
        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", nullValue()));

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sellerId": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void conflictMissingAndInvalidInputReturnExpectedStatusCodes() throws Exception {
        long sellerOneId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\"]"
        );
        long sellerTwoId = createProfile(
                "Loom Craft",
                "loom@example.test",
                "Woven goods",
                "[\"textiles\"]"
        );

        // 409 Conflict on duplicate email (case-insensitive) during POST, PUT, and PATCH
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Duplicate Shop",
                                  "email": "CLAY@EXAMPLE.TEST",
                                  "description": "Duplicate email",
                                  "makerCategories": ["ceramics"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/profiles/{id}", sellerTwoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Loom Craft",
                                  "email": "clay@example.test",
                                  "description": "Woven goods",
                                  "makerCategories": ["textiles"]
                                }
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", sellerTwoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "CLAY@example.test"
                                }
                                """))
                .andExpect(status().isConflict());

        // 404 Not Found for missing records and unknown owners
        mockMvc.perform(get("/api/profiles/99999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/99999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/by-owner/99999")).andExpect(status().isNotFound());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Orphan Mug",
                                  "description": "No owner",
                                  "categoryTags": ["drinkware"],
                                  "sellerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        long mugId = createListing("Tea Mug", "Blue mug", "[\"drinkware\"]", sellerOneId);
        mockMvc.perform(patch("/api/listings/{id}", mugId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sellerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // 400 Bad Request for invalid payloads and missing/blank query parameters
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "   ",
                                  "email": "not-an-email",
                                  "description": "Invalid",
                                  "makerCategories": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Valid Name",
                                  "description": "Bad tags",
                                  "categoryTags": ["   "],
                                  "sellerId": %d
                                }
                                """.formatted(sellerOneId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search").param("tag", "   ")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search").param("tag", "")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/not-a-number")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/profiles/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Ghost",
                                  "email": "ghost@example.test",
                                  "description": "Missing",
                                  "makerCategories": ["ceramics"]
                                }
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/profiles/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shopName\": \"Ghost\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/listings/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ghost Mug",
                                  "description": "Missing",
                                  "categoryTags": ["drinkware"],
                                  "sellerId": %d
                                }
                                """.formatted(sellerOneId)))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/listings/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Ghost Mug\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emptyPatchWhitespaceDescriptionPutNullDescriptionAndMultiListingOwnerLookup() throws Exception {
        long sellerId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"Ceramics\", \"ceramics\", \"tableware\"]"
        );
        long firstMugId = createListing(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                "[\"drinkware\", \"Ceramics\", \"ceramics\"]",
                sellerId
        );
        long secondBowlId = createListing(
                "Serving bowl",
                "Speckled ceramic bowl",
                "[\"tableware\", \"ceramics\"]",
                sellerId
        );

        // Input tag deduplication preserves first casing and removes case duplicates
        mockMvc.perform(get("/api/profiles/{id}", sellerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("Ceramics", "tableware")));

        // Empty PATCH {} is a no-op and preserves all fields
        mockMvc.perform(patch("/api/profiles/{id}", sellerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")))
                .andExpect(jsonPath("$.description", is("Makes ceramic kitchenware")));

        // Blank whitespace description in PATCH is rejected with 400
        mockMvc.perform(patch("/api/profiles/{id}", sellerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"   \"}"))
                .andExpect(status().isBadRequest());

        // PUT without optional description clears description to null
        mockMvc.perform(put("/api/profiles/{id}", sellerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay Studio",
                                  "email": "clay@example.test",
                                  "makerCategories": ["ceramics"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", nullValue()));

        // Multiple listings for one owner & distinct tag search returns each match once without entity leak
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", sellerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is((int) firstMugId)))
                .andExpect(jsonPath("$[1].id", is((int) secondBowlId)))
                .andExpect(jsonPath("$[0].owner").doesNotExist());

        mockMvc.perform(get("/api/listings/search").param("tag", "CERAMICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    private long createProfile(String shopName, String email, String description, String categoriesJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "%s",
                                  "email": "%s",
                                  "description": "%s",
                                  "makerCategories": %s
                                }
                                """.formatted(shopName, email, description, categoriesJson)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }

    private long createListing(String name, String description, String tagsJson, long sellerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "description": "%s",
                                  "categoryTags": %s,
                                  "sellerId": %d
                                }
                                """.formatted(name, description, tagsJson, sellerId)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
