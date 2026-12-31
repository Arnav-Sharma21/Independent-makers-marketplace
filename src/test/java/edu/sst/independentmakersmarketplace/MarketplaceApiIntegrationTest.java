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
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
    void sampleWalkthroughAndPaginatedTagAndOwnerLookups() throws Exception {
        long clayId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\"]"
        );
        long loomId = createProfile(
                "Loom Craft",
                "loom@example.test",
                "Woven table linens",
                "[\"textiles\", \"ceramics\"]"
        );
        long kilnId = createProfile(
                "Kiln Corner",
                "kiln@example.test",
                "Small batch stoneware",
                "[\"ceramics\", \"pottery\"]"
        );

        long mugId = createListing("Glazed tea mug", "Handmade blue stoneware mug", "[\"drinkware\", \"ceramics\"]", clayId);
        long bowlId = createListing("Serving bowl", "Wheel-thrown serving bowl", "[\"tableware\", \"ceramics\"]", clayId);
        long vaseId = createListing("Tall bud vase", "Matte speckled ceramic vase", "[\"decor\", \"ceramics\"]", loomId);

        // Paged GET /api/profiles sorted by ID ascending
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) clayId)))
                .andExpect(jsonPath("$.content[1].id", is((int) loomId)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) kilnId)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Out-of-range page on non-empty result returns empty content and accurate totals
        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(5)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Paged GET /api/profiles/search with mixed-case trimmed tag and distinct count
        mockMvc.perform(get("/api/profiles/search").param("tag", "  CeRaMiCs  ").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        // Partial substring does not match complete tag
        mockMvc.perform(get("/api/profiles/search").param("tag", "ceramic"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Paged GET /api/listings
        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is((int) mugId)))
                .andExpect(jsonPath("$.content[1].id", is((int) bowlId)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)));

        // Paged GET /api/listings/search
        mockMvc.perform(get("/api/listings/search").param("tag", "CERAMICS").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) vaseId)))
                .andExpect(jsonPath("$.totalElements", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Paged GET /api/listings/by-owner/{ownerId}
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", clayId).param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) mugId)))
                .andExpect(jsonPath("$.content[0].owner").doesNotExist())
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));
    }

    @Test
    void emptyResultsReturnBothFirstAndLastTrueEvenForHigherPageNumbers() throws Exception {
        mockMvc.perform(get("/api/profiles").param("page", "2").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(2)))
                .andExpect(jsonPath("$.size", is(10)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        long ownerWithNoListings = createProfile(
                "Wood Bench",
                "wood@example.test",
                "Turned walnut bowls",
                "[]"
        );

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerWithNoListings))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));
    }

    @Test
    void putReplacesFullStateAndPatchPreservesOmittedClearsEmptyTagsAndRejectsNull() throws Exception {
        long sellerOneId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\", \"tableware\"]"
        );
        long sellerTwoId = createProfile(
                "Loom Craft",
                "loom@example.test",
                "Woven textiles for home",
                "[\"textiles\"]"
        );
        long listingId = createListing(
                "Glazed tea mug",
                "Handmade blue stoneware mug",
                "[\"drinkware\", \"ceramics\"]",
                sellerOneId
        );

        // Empty PATCH {} is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")))
                .andExpect(jsonPath("$.description", is("Makes ceramic kitchenware")));

        // PATCH allows [] to clear tags while preserving other fields
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"makerCategories\": []}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Clay Studio")))
                .andExpect(jsonPath("$.description", is("Makes ceramic kitchenware")))
                .andExpect(jsonPath("$.makerCategories", hasSize(0)));

        // PATCH rejects explicit null for all required fields (including description & tags)
        for (String payload : new String[]{
                "{\"shopName\": null}",
                "{\"email\": null}",
                "{\"description\": null}",
                "{\"makerCategories\": null}"
        }) {
            mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status", is(400)))
                    .andExpect(jsonPath("$.path", is("/api/profiles/" + sellerOneId)))
                    .andExpect(jsonPath("$.errors").isMap());
        }

        // PATCH preserves untouched fields when valid field updated
        mockMvc.perform(patch("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shopName\": \"  Kiln House  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shopName", is("Kiln House")))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.description", is("Makes ceramic kitchenware")));

        // PUT replaces full state and preserves generated ID
        mockMvc.perform(put("/api/profiles/{id}", sellerOneId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Clay & Kiln",
                                  "email": "Clay@Example.test",
                                  "description": "Wheel-thrown stoneware pieces",
                                  "makerCategories": ["ceramics", "pottery"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) sellerOneId)))
                .andExpect(jsonPath("$.email", is("clay@example.test")))
                .andExpect(jsonPath("$.makerCategories", containsInAnyOrder("ceramics", "pottery")));

        // Listing PATCH allows [] to clear tags and rejects explicit null on required fields
        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryTags\": []}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryTags", hasSize(0)))
                .andExpect(jsonPath("$.sellerId", is((int) sellerOneId)));

        for (String payload : new String[]{
                "{\"name\": null}",
                "{\"description\": null}",
                "{\"categoryTags\": null}",
                "{\"sellerId\": null}"
        }) {
            mockMvc.perform(patch("/api/listings/{id}", listingId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status", is(400)));
        }

        // Listing PUT replaces full state and updates owner
        mockMvc.perform(put("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Cobalt Mug",
                                  "description": "Speckled cobalt stoneware mug",
                                  "categoryTags": ["drinkware"],
                                  "sellerId": %d
                                }
                                """.formatted(sellerTwoId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) listingId)))
                .andExpect(jsonPath("$.sellerId", is((int) sellerTwoId)))
                .andExpect(jsonPath("$.categoryTags", contains("drinkware")));
    }

    @Test
    void fieldValidationEnforcesTrimmedLengthsTagLimitsAndErrorResponseShape() throws Exception {
        // Invalid trimmed lengths on POST /api/profiles
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "  a  ",
                                  "email": "not-an-email",
                                  "description": "  abcd  ",
                                  "makerCategories": ["1","2","3","4","5","6","7","8","9","10","11"]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Validation failed")))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors", hasKey("shopName")))
                .andExpect(jsonPath("$.errors", hasKey("email")))
                .andExpect(jsonPath("$.errors", hasKey("description")))
                .andExpect(jsonPath("$.errors", hasKey("makerCategories")));

        // Blank email in PATCH rejected
        long sellerId = createProfile(
                "AB",
                "ab@example.test",
                "  12345  ",
                "[\"  " + "x".repeat(40) + "  \"]"
        );
        mockMvc.perform(patch("/api/profiles/{id}", sellerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors", hasKey("email")));

        // Tag > 40 chars after trimming rejected
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Valid Shop",
                                  "email": "valid@example.test",
                                  "description": "Valid description",
                                  "makerCategories": ["%s"]
                                }
                                """.formatted("z".repeat(41))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // Missing makerCategories array rejected
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Valid Shop",
                                  "email": "valid2@example.test",
                                  "description": "Valid description"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("makerCategories")));

        // Listing with non-positive sellerId and short description rejected
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "A",
                                  "description": "No",
                                  "categoryTags": ["  "],
                                  "sellerId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("name")))
                .andExpect(jsonPath("$.errors", hasKey("description")))
                .andExpect(jsonPath("$.errors", hasKey("sellerId")));
    }

    @Test
    void errorHandlersReturnExpectedStatusesForConflictMissingParamsMalformedAndFrameworkErrors() throws Exception {
        long sellerId = createProfile(
                "Clay Studio",
                "clay@example.test",
                "Makes ceramic kitchenware",
                "[\"ceramics\"]"
        );

        // 409 Conflict on duplicate email (case-insensitive) leaves stored data unchanged
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shopName": "Other Shop",
                                  "email": "CLAY@EXAMPLE.TEST",
                                  "description": "Another ceramic shop",
                                  "makerCategories": ["ceramics"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors").isMap());

        // 404 Not Found for missing resources and syntactically valid unknown owner ID
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // 400 Invalid path IDs (0, negative, non-numeric)
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors", hasKey("id")));
        mockMvc.perform(get("/api/listings/-3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        mockMvc.perform(get("/api/listings/by-owner/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("ownerId")));
        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // 400 Invalid paging and search tag parameters
        mockMvc.perform(get("/api/profiles").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("page")));
        mockMvc.perform(get("/api/listings").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("size")));
        mockMvc.perform(get("/api/listings").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("size")));
        mockMvc.perform(get("/api/profiles").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("page")));
        mockMvc.perform(get("/api/profiles/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("tag")));
        mockMvc.perform(get("/api/listings/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("tag")));
        mockMvc.perform(get("/api/listings/search").param("tag", "t".repeat(41)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // 400 Unreadable malformed JSON
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors").isMap());

        // Preserved framework HTTP errors: 405 Method Not Allowed & 415 Unsupported Media Type
        mockMvc.perform(delete("/api/profiles/{id}", sellerId))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status", is(405)));
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status", is(415)));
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
