package com.financeapp.account;

import com.financeapp.common.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AccountControllerIT extends BaseIntegrationTest {

    @Test
    void shouldCreateAccountSuccessfully() throws Exception {
        String token = registerAndGetToken("account_create@email.com");
        var request = new AccountRequest("Nubank", AccountType.CHECKING);

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nubank"))
                .andExpect(jsonPath("$.type").value("CHECKING"))
                .andExpect(jsonPath("$.balance").value(0));
    }

    @Test
    void shouldReturnAccountsOnlyForAuthenticatedUser() throws Exception {
        String token1 = registerAndGetToken("account_user1@email.com");
        String token2 = registerAndGetToken("account_user2@email.com");

        var request = new AccountRequest("Nubank", AccountType.CHECKING);

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token1)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/accounts")
                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsMissing() throws Exception {
        mockMvc.perform(get("/api/v1/accounts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotBelongToUser() throws Exception {
        String token1 = registerAndGetToken("account_owner@email.com");
        String token2 = registerAndGetToken("account_other@email.com");

        var request = new AccountRequest("Nubank", AccountType.CHECKING);

        String response = mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token1)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String accountId = objectMapper.readTree(response).get("id").asString();

        mockMvc.perform(get("/api/v1/accounts/" + accountId)
                .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound());
    }
}