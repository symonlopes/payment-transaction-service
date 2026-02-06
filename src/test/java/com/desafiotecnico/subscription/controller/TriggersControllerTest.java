package com.desafiotecnico.subscription.controller;

import com.desafiotecnico.subscription.dto.request.PaymentTransactionCreationRequest;
import com.desafiotecnico.subscription.dto.request.PaymentTransactionEnqueuRequest;
import com.desafiotecnico.subscription.dto.response.PaymentTransactionCreationResponse;
import com.desafiotecnico.subscription.dto.response.PaymentTransactionEnqueueResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafiotecnico.subscription.domain.Subscription;
import com.desafiotecnico.subscription.domain.SubscriptionStatus;
import com.desafiotecnico.subscription.repository.SubscriptionRepository;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
public class TriggersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void generatePaymentTransactions_ReturnsCount() throws Exception {
        // Setup: Create a subscription expiring today
        var subscription = Subscription.builder()
                .id(UUID.randomUUID())
                .usuarioId(UUID.randomUUID())
                .plano("PREMIUM")
                .priceInCents(3990)
                .dataInicio(LocalDate.now().minusMonths(1))
                .dataExpiracao(LocalDate.now())
                .status(SubscriptionStatus.ATIVA)
                .autoRenew(true)
                .build();
        subscriptionRepository.save(subscription);

        var request = PaymentTransactionCreationRequest.builder()
                .dateToProcess(LocalDate.now())
                .build();

        MvcResult result = mockMvc.perform(post("/triggers/generate-payment-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                PaymentTransactionCreationResponse.class);

        log.info("Payment transactions created count: {}", response.getCreatedTransactionsCount());

        assertNotNull(response.getCreatedTransactionsCount());
        assertTrue(response.getCreatedTransactionsCount() > 0);
    }

    @Test
    void enqueuePaymentTransactions_ReturnsCount() throws Exception {
        var request = PaymentTransactionEnqueuRequest.builder()
                .dateToProcess(LocalDate.now())
                .limit(10)
                .build();

        MvcResult result = mockMvc.perform(post("/triggers/enqueue-payment-transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                PaymentTransactionEnqueueResponse.class);

        log.info("Payment transactions enqueued count: {}", response.getEnqueuedTransactionsCount());

        assertNotNull(response.getEnqueuedTransactionsCount());
        assertTrue(response.getEnqueuedTransactionsCount() >= 0);
    }
}
