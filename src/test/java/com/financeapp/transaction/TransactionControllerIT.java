package com.financeapp.transaction;

import com.financeapp.account.AccountRequest;
import com.financeapp.account.AccountType;
import com.financeapp.common.BaseIntegrationTest;
import com.financeapp.common.TransactionType;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class TransactionControllerIT extends BaseIntegrationTest {

    @Test
    void shouldCreateTransactionAndUpdateAccountBalanceSuccessfully() throws Exception {
        String token = registerAndGetToken("transaction_create@email.com");
        String accountId = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);
        String categoryId = createCategoryAndGetId(token, "Deposits");
        LocalDate date = LocalDate.now();
        var request = new TransactionRequest(
                BigDecimal.TEN, date,
                "Test transaction", TransactionType.INCOME,
                TransactionStatus.PENDING, UUID.fromString(accountId), UUID.fromString(categoryId));

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.amount").value(10.0))
                .andExpect(jsonPath("$.date").value(date.toString()))
                .andExpect(jsonPath("$.description").value("Test transaction"))
                .andExpect(jsonPath("$.type").value(TransactionType.INCOME.name()))
                .andExpect(jsonPath("$.status").value(TransactionStatus.PENDING.name()))
                .andExpect(jsonPath("$.accountId").value(accountId))
                .andExpect(jsonPath("$.categoryId").value(categoryId));

        mockMvc.perform(get("/api/v1/accounts/"+accountId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accountId))
                .andExpect(jsonPath("$.balance").value(10.0));
    }

    @Test
    void shouldDeleteTransactionAndUpdateAccountBalanceSuccessfully() throws Exception {
        String token = registerAndGetToken("transaction_delete@email.com");
        String accountId = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);
        String categoryId = createCategoryAndGetId(token, "Deposits");
        LocalDate date = LocalDate.now();
        var request = new TransactionRequest(
                BigDecimal.TEN, date,
                "Test transaction", TransactionType.INCOME,
                TransactionStatus.PENDING, UUID.fromString(accountId), UUID.fromString(categoryId));

        var result = mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String transactionId = JsonPath.read(result, "$.id");

        mockMvc.perform(delete("/api/v1/transactions/"+transactionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/accounts/"+accountId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accountId))
                .andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void shouldReturnNotFoundWhenTransactionDoesNotBelongToUser() throws Exception {
        String token1 = registerAndGetToken("transaction_delete1@email.com");
        String token2 = registerAndGetToken("transaction_delete2@email.com");
        String accountId = createAccountAndGetId(token1, "Nubank", AccountType.CHECKING);
        String categoryId = createCategoryAndGetId(token1, "Deposits");
        LocalDate date = LocalDate.now();
        var request = new TransactionRequest(
                BigDecimal.TEN, date,
                "Test transaction", TransactionType.INCOME,
                TransactionStatus.PENDING, UUID.fromString(accountId), UUID.fromString(categoryId));

        var result = mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token1)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String transactionId = JsonPath.read(result, "$.id");

        mockMvc.perform(delete("/api/v1/transactions/"+transactionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isNotFound());
    }
}
