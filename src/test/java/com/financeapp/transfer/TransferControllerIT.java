package com.financeapp.transfer;

import com.financeapp.account.AccountType;
import com.financeapp.common.BaseIntegrationTest;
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

public class TransferControllerIT extends BaseIntegrationTest {

    @Test
    void shouldTransferFundsBetweenAccountsSuccessfully() throws Exception {
        String token = registerAndGetToken("transferCreate@email.com");

        String account1Id = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);
        String account2Id = createAccountAndGetId(token, "Itau", AccountType.CHECKING);
        LocalDate now = LocalDate.now();

        TransferRequest request = new TransferRequest(
                UUID.fromString(account1Id),
                UUID.fromString(account2Id),
                BigDecimal.TEN,
                now,
                "Transfer Test"
        );

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.originAccountId").value(account1Id))
                .andExpect(jsonPath("$.destinationAccountId").value(account2Id))
                .andExpect(jsonPath("$.amount").value(10.0))
                .andExpect(jsonPath("$.date").value(now.toString()))
                .andExpect(jsonPath("$.description").value("Transfer Test"));

        mockMvc.perform(get("/api/v1/accounts/"+account1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account1Id))
                .andExpect(jsonPath("$.balance").value(-10.0));

        mockMvc.perform(get("/api/v1/accounts/"+account2Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account2Id))
                .andExpect(jsonPath("$.balance").value(10.0));
    }

    @Test
    void shouldDeleteTransferAndUpdateBalancesSuccessfully() throws Exception {
        String token = registerAndGetToken("transferDelete@email.com");

        String account1Id = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);
        String account2Id = createAccountAndGetId(token, "Itau", AccountType.CHECKING);

        TransferRequest request = new TransferRequest(
                UUID.fromString(account1Id),
                UUID.fromString(account2Id),
                BigDecimal.TEN,
                LocalDate.now(),
                "Transfer Test"
        );

        var response = mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String transferId = JsonPath.read(response, "$.id");

        mockMvc.perform(delete("/api/v1/transfers/"+transferId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/accounts/"+account1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account1Id))
                .andExpect(jsonPath("$.balance").value(0.0));

        mockMvc.perform(get("/api/v1/accounts/"+account2Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account2Id))
                .andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void shouldReturnConflictWhenOriginAndDestinationAccountsAreTheSame() throws Exception {
        String token = registerAndGetToken("transferConflict@email.com");

        String accountId = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);

        TransferRequest request = new TransferRequest(
                UUID.fromString(accountId),
                UUID.fromString(accountId),
                BigDecimal.TEN,
                LocalDate.now(),
                "Transfer Test"
        );

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

    }

    @Test
    void shouldReturnNotFoundWhenAccountIsNotFromUser() throws Exception {
        String token1 = registerAndGetToken("transferUser1@email.com");
        String token2 = registerAndGetToken("transferUser2@email.com");

        String account1Id = createAccountAndGetId(token1, "Nubank", AccountType.CHECKING);
        String account2Id = createAccountAndGetId(token2, "Itau", AccountType.CHECKING);

        TransferRequest request = new TransferRequest(
                UUID.fromString(account1Id),
                UUID.fromString(account2Id),
                BigDecimal.TEN,
                LocalDate.now(),
                "Transfer Test"
        );

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token1)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotDeleteTransactionFromATransfer() throws Exception{
        String token = registerAndGetToken("transferTransactionDelete@email.com");

        String account1Id = createAccountAndGetId(token, "Nubank", AccountType.CHECKING);
        String account2Id = createAccountAndGetId(token, "Itau", AccountType.CHECKING);

        TransferRequest request = new TransferRequest(
                UUID.fromString(account1Id),
                UUID.fromString(account2Id),
                BigDecimal.TEN,
                LocalDate.now(),
                "Transfer Test"
        );

        mockMvc.perform(post("/api/v1/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        var result = mockMvc.perform(get("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String transactionId = JsonPath.read(result, "$[0].id");

        mockMvc.perform(delete("/api/v1/transactions/" + transactionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnprocessableContent());

    }

}
