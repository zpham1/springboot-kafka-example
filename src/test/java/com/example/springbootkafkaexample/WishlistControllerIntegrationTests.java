package com.example.springbootkafkaexample;

import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class WishlistControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void exposesHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/wishlists/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Readiness probe received. Service is up and running."));
    }

    @Test
    void rejectsInvalidCreatesAndReturnsNotFoundForMissingResources() throws Exception {
        mockMvc.perform(post("/api/wishlists")
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": " ",
                                  "wishlistName": "Invalid"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/wishlists/missing").with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/wishlists/missing")
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "customer",
                                  "wishlistName": "Missing"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/wishlists/missing/items").with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/wishlists/items/missing")
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Missing item"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/wishlists/items/missing").with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/wishlists/missing").with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/wishlists/items/missing").with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());
    }

    @Test
    void initializesAndRefreshesMetadataFromJwtClientClaims() throws Exception {
        MvcResult wishlistCreateResult = mockMvc.perform(post("/api/wishlists")
                        .with(jwtRequest("creation-channel"))
                        .header("clientId", "untrusted-header")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Metadata wishlist"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        WishlistResponse createdWishlist =
                jsonMapper.readValue(wishlistCreateResult.getResponse().getContentAsString(), WishlistResponse.class);

        assertThat(createdWishlist.updatedChannel()).isEqualTo(createdWishlist.createChannel());
        assertThat(createdWishlist.lastUpdatedTimestamp()).isEqualTo(createdWishlist.createdTimestamp());

        mockMvc.perform(put("/api/wishlists/" + createdWishlist.wishlistId())
                        .with(jwtRequest("update-channel"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Missing update channel"
                                }
                                """))
                .andExpect(status().isOk());

        MvcResult wishlistUpdateResult = mockMvc.perform(put("/api/wishlists/" + createdWishlist.wishlistId())
                        .with(jwtRequest("update-channel"))
                        .header("clientId", "untrusted-header")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Updated metadata wishlist"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        WishlistResponse updatedWishlist =
                jsonMapper.readValue(wishlistUpdateResult.getResponse().getContentAsString(), WishlistResponse.class);

        assertThat(updatedWishlist.createChannel()).isEqualTo("creation-channel");
        assertThat(updatedWishlist.updatedChannel()).isEqualTo("update-channel");
        assertThat(updatedWishlist.createdTimestamp()).isEqualTo(createdWishlist.createdTimestamp());
        assertThat(updatedWishlist.lastUpdatedTimestamp()).isNotEqualTo(createdWishlist.lastUpdatedTimestamp());

        MvcResult itemCreateResult = mockMvc.perform(post("/api/wishlists/" + createdWishlist.wishlistId() + "/items")
                        .with(keycloakJwtRequest("item-creation-channel"))
                        .header("clientId", "untrusted-header")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "metadata-product"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        WishlistItemResponse createdItem =
                jsonMapper.readValue(itemCreateResult.getResponse().getContentAsString(), WishlistItemResponse.class);

        assertThat(createdItem.updatedChannel()).isEqualTo(createdItem.createChannel());
        assertThat(createdItem.lastUpdatedTimestamp()).isEqualTo(createdItem.createdTimestamp());

        mockMvc.perform(put("/api/wishlists/items/" + createdItem.itemId())
                        .with(jwtRequest("item-update-channel"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Missing update channel"
                                }
                                """))
                .andExpect(status().isOk());

        MvcResult itemUpdateResult = mockMvc.perform(put("/api/wishlists/items/" + createdItem.itemId())
                        .with(jwtRequest("item-update-channel"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Updated metadata item"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        WishlistItemResponse updatedItem =
                jsonMapper.readValue(itemUpdateResult.getResponse().getContentAsString(), WishlistItemResponse.class);

        assertThat(updatedItem.createChannel()).isEqualTo("item-creation-channel");
        assertThat(updatedItem.updatedChannel()).isEqualTo("item-update-channel");
        assertThat(updatedItem.createdTimestamp()).isEqualTo(createdItem.createdTimestamp());
        assertThat(updatedItem.lastUpdatedTimestamp()).isNotEqualTo(createdItem.lastUpdatedTimestamp());
        mockMvc.perform(delete("/api/wishlists/items/" + createdItem.itemId())
                        .with(jwtRequest("delete-channel")))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/wishlists/" + createdWishlist.wishlistId())
                        .with(jwtRequest("delete-channel")))
                .andExpect(status().isOk());
    }

    @Test
    void requiresJwtAndScopesForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/wishlists")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/wishlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"customer","wishlistName":"Wishlist"}
                                """))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/wishlists")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_wishlist.write"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/wishlists")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_wishlist.read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"customer","wishlistName":"Wishlist"}
                                """))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/wishlists")
                        .with(jwt()
                                .jwt(token -> token.audience(List.of("wishlist-api")))
                                .authorities(
                                        new SimpleGrantedAuthority("SCOPE_wishlist.read"),
                                        new SimpleGrantedAuthority("SCOPE_wishlist.write")
                                ))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"customer","wishlistName":"Wishlist"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void performsCrudForWishlistAndItems() throws Exception {
        String wishlistLocation = mockMvc.perform(post("/api/wishlists")
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "integration-customer",
                                  "wishlistName": "Weekend plans",
                                  "wishlistDescription": "Things to do"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.wishlistId").exists())
                .andReturn()
                .getResponse()
                .getHeader(HttpHeaders.LOCATION);
        String wishlistPath = URI.create(wishlistLocation).getPath();

        mockMvc.perform(post(wishlistPath + "/items")
                        .with(jwtRequest(" "))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "invalid-item"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get(wishlistPath).with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishlistName").value("Weekend plans"));

        mockMvc.perform(get(wishlistPath + "/items").with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put(wishlistPath)
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "integration-customer",
                                  "wishlistName": "Updated plans",
                                  "wishlistDescription": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishlistName").value("Updated plans"));

        mockMvc.perform(get("/api/wishlists").with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].wishlistName", hasItem("Updated plans")));

        String itemLocation = mockMvc.perform(post(wishlistPath + "/items")
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "integration-item",
                                  "itemLOB": "activities",
                                  "itemSourceCode": "activity-1",
                                  "itemNotes": "Book ahead"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemId").exists())
                .andReturn()
                .getResponse()
                .getHeader(HttpHeaders.LOCATION);
        String itemPath = URI.create(itemLocation).getPath();
        String itemId = itemPath.substring(itemPath.lastIndexOf('/') + 1);
        String itemResourcePath = "/api/wishlists/items/" + itemId;

        mockMvc.perform(get(wishlistPath + "/items").with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemSourceId").value("integration-item"));

        mockMvc.perform(get(itemResourcePath).with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemNotes").value("Book ahead"));

        mockMvc.perform(put(itemResourcePath)
                        .with(jwtRequest("integration-test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "integration-item",
                                  "itemLOB": "activities",
                                  "itemSourceCode": "activity-1",
                                  "itemNotes": "Updated notes"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemNotes").value("Updated notes"));

        mockMvc.perform(delete(itemResourcePath).with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wishlist item deleted successfully"));
        mockMvc.perform(get(itemResourcePath).with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(wishlistPath).with(jwtRequest("integration-test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wishlist deleted successfully"));
        mockMvc.perform(get(wishlistPath).with(jwtRequest("integration-test")))
                .andExpect(status().isNotFound());
    }

    private static RequestPostProcessor jwtRequest(String clientId) {
        return jwt().jwt(token -> token
                .claim("client_id", clientId)
                .claim("scope", "wishlist.read wishlist.write")
                .audience(List.of("wishlist-api")));
    }

    private static RequestPostProcessor keycloakJwtRequest(String clientId) {
        return jwt().jwt(token -> token
                .claim("azp", clientId)
                .claim("scope", "wishlist.read wishlist.write")
                .audience(List.of("wishlist-api")));
    }
}
