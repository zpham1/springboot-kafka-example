package com.example.springbootkafkaexample;

import com.example.springbootkafkaexample.contract.WishlistItemResponse;
import com.example.springbootkafkaexample.contract.WishlistResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": " ",
                                  "wishlistName": "Invalid",
                                  "createChannel": "test"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/wishlists/missing"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/wishlists/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "customer",
                                  "wishlistName": "Missing",
                                  "updatedChannel": "test"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/wishlists/missing/items"))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/wishlists/items/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Missing item",
                                  "updatedChannel": "test"
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/wishlists/items/missing"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/wishlists/missing"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/wishlists/items/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void initializesAndRefreshesCreateAndUpdateMetadata() throws Exception {
        MvcResult wishlistCreateResult = mockMvc.perform(post("/api/wishlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Metadata wishlist",
                                  "createChannel": "creation-channel"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        WishlistResponse createdWishlist =
                jsonMapper.readValue(wishlistCreateResult.getResponse().getContentAsString(), WishlistResponse.class);

        assertThat(createdWishlist.updatedChannel()).isEqualTo(createdWishlist.createChannel());
        assertThat(createdWishlist.lastUpdatedTimestamp()).isEqualTo(createdWishlist.createdTimestamp());

        mockMvc.perform(put("/api/wishlists/" + createdWishlist.wishlistId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Missing update channel"
                                }
                                """))
                .andExpect(status().isBadRequest());

        MvcResult wishlistUpdateResult = mockMvc.perform(put("/api/wishlists/" + createdWishlist.wishlistId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "metadata-customer",
                                  "wishlistName": "Updated metadata wishlist",
                                  "updatedChannel": "update-channel"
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "metadata-product",
                                  "createChannel": "item-creation-channel"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        WishlistItemResponse createdItem =
                jsonMapper.readValue(itemCreateResult.getResponse().getContentAsString(), WishlistItemResponse.class);

        assertThat(createdItem.updatedChannel()).isEqualTo(createdItem.createChannel());
        assertThat(createdItem.lastUpdatedTimestamp()).isEqualTo(createdItem.createdTimestamp());

        mockMvc.perform(put("/api/wishlists/items/" + createdItem.itemId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Missing update channel"
                                }
                                """))
                .andExpect(status().isBadRequest());

        MvcResult itemUpdateResult = mockMvc.perform(put("/api/wishlists/items/" + createdItem.itemId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemNotes": "Updated metadata item",
                                  "updatedChannel": "item-update-channel"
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
    }

    @Test
    void performsCrudForWishlistAndItems() throws Exception {
        String wishlistLocation = mockMvc.perform(post("/api/wishlists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "integration-customer",
                                  "wishlistName": "Weekend plans",
                                  "wishlistDescription": "Things to do",
                                  "createChannel": "integration-test"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.wishlistId").exists())
                .andReturn()
                .getResponse()
                .getHeader(HttpHeaders.LOCATION);
        String wishlistPath = URI.create(wishlistLocation).getPath();

        mockMvc.perform(post(wishlistPath + "/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "invalid-item",
                                  "createChannel": " "
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(wishlistPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishlistName").value("Weekend plans"));

        mockMvc.perform(get(wishlistPath + "/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(put(wishlistPath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "integration-customer",
                                  "wishlistName": "Updated plans",
                                  "wishlistDescription": "Updated description",
                                  "createChannel": "integration-test",
                                  "updatedChannel": "integration-test"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wishlistName").value("Updated plans"));

        mockMvc.perform(get("/api/wishlists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].wishlistName", hasItem("Updated plans")));

        String itemLocation = mockMvc.perform(post(wishlistPath + "/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "integration-item",
                                  "itemLOB": "activities",
                                  "itemSourceCode": "activity-1",
                                  "itemNotes": "Book ahead",
                                  "createChannel": "integration-test"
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

        mockMvc.perform(get(wishlistPath + "/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemSourceId").value("integration-item"));

        mockMvc.perform(get(itemResourcePath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemNotes").value("Book ahead"));

        mockMvc.perform(put(itemResourcePath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemSourceId": "integration-item",
                                  "itemLOB": "activities",
                                  "itemSourceCode": "activity-1",
                                  "itemNotes": "Updated notes",
                                  "updatedChannel": "integration-test"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemNotes").value("Updated notes"));

        mockMvc.perform(delete(itemResourcePath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wishlist item deleted successfully"));
        mockMvc.perform(get(itemResourcePath))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(wishlistPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wishlist deleted successfully"));
        mockMvc.perform(get(wishlistPath))
                .andExpect(status().isNotFound());
    }
}
