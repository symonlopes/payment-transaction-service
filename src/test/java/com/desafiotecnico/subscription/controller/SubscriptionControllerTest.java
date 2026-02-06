package com.desafiotecnico.subscription.controller;

import com.desafiotecnico.subscription.dto.TestNewSubscriptionResponse;
import com.desafiotecnico.subscription.error.ApiError;
import com.desafiotecnico.subscription.utils.SubscriptionTestUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Slf4j
public class SubscriptionControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void createSubscription_WithValidRequest_ReturnsCreated() throws Exception {

                var request = SubscriptionTestUtils.createValidRequest();

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                                TestNewSubscriptionResponse.class);

                log.info("Subscription created: {}", response);

                assertEquals(request.getId(), response.getId());
                assertEquals(request.getUsuarioId(), response.getUsuarioId());
                assertEquals(request.getPlano(), response.getPlano());
                assertEquals(request.getPriceInCents(), response.getPriceInCents());
                assertEquals(request.getDataInicio(), response.getDataInicio());
                assertEquals(request.getDataExpiracao(), response.getDataExpiracao());
                assertEquals(request.getStatus(), response.getStatus());
        }

        @Test
        void createSubscription_WithBasicPlan_ReturnsCreated() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setPlano("BASICO");
                request.setPriceInCents(1990);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                                TestNewSubscriptionResponse.class);

                log.info("Subscription created: {}", response);

                assertEquals(request.getUsuarioId(), response.getUsuarioId());
                assertEquals(request.getPlano(), response.getPlano());
                assertEquals(request.getPriceInCents(), response.getPriceInCents());
        }

        @Test
        void createSubscription_WithPremiumPlan_ReturnsCreated() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setPlano("PREMIUM");
                request.setPriceInCents(3990);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                                TestNewSubscriptionResponse.class);

                log.info("Subscription created: {}", response);

                assertEquals(request.getUsuarioId(), response.getUsuarioId());
                assertEquals(request.getPlano(), response.getPlano());
                assertEquals(request.getPriceInCents(), response.getPriceInCents());
        }

        @Test
        void createSubscription_WithFamilyPlan_ReturnsCreated() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setPlano("FAMILIA");
                request.setPriceInCents(5990);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                var response = objectMapper.readValue(result.getResponse().getContentAsString(),
                                TestNewSubscriptionResponse.class);

                log.info("Subscription created: {}", response);

                assertEquals(request.getUsuarioId(), response.getUsuarioId());
                assertEquals(request.getPlano(), response.getPlano());
                assertEquals(request.getPriceInCents(), response.getPriceInCents());
        }

        @Test
        void createSubscription_ActiveSubscriptionExists_ReturnsError() throws Exception {

                var request1 = SubscriptionTestUtils.createValidRequest();

                mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request1)))
                                .andExpect(status().isCreated());

                var request2 = SubscriptionTestUtils.createValidRequest();

                // Usa o mesmo id
                request2.setUsuarioId(request1.getUsuarioId());

                MvcResult result2 = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request2)))
                                .andReturn(); // Expect failure or specific error

                if (result2.getResponse().getStatus() == 201) {
                        throw new RuntimeException("Should have failed but returned 201");
                }

                var apiError = objectMapper.readValue(result2.getResponse().getContentAsString(), ApiError.class);
                assertEquals("ACTIVE_SUBSCRIPTION_EXISTS", apiError.getCode());
        }

        @Test
        void createSubscription_InvalidId_ReturnsError() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setUsuarioId(null);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andReturn();

                var apiError = objectMapper.readValue(result.getResponse().getContentAsString(), ApiError.class);
                assertEquals("VALIDATION_ERROR", apiError.getCode());
        }

        @Test
        void createSubscription_InvalidDataExpiracao_ReturnsError() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setDataExpiracao(null);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andReturn();

                var apiError = objectMapper.readValue(result.getResponse().getContentAsString(), ApiError.class);
                assertEquals("VALIDATION_ERROR", apiError.getCode());
        }

        @Test
        void createSubscription_InvalidStartDate_ReturnsError() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setDataInicio(null);

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andReturn();

                var apiError = objectMapper.readValue(result.getResponse().getContentAsString(), ApiError.class);
                assertEquals("VALIDATION_ERROR", apiError.getCode());
        }

        @Test
        void createSubscription_InvalidStartDateFormat_ReturnsError() throws Exception {
                var request = SubscriptionTestUtils.createValidRequest();
                request.setDataInicio("01/02/2026");

                MvcResult result = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andReturn();

                var apiError = objectMapper.readValue(result.getResponse().getContentAsString(), ApiError.class);
                assertEquals("VALIDATION_ERROR", apiError.getCode());
        }

        @Test
        void cancelSubscription_ReturnsActiveUntilAndCanceledAt() throws Exception {

                var request = SubscriptionTestUtils.createValidRequest();
                MvcResult createResult = mockMvc.perform(post("/subscriptions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                var createdSubscription = objectMapper.readValue(createResult.getResponse().getContentAsString(),
                                TestNewSubscriptionResponse.class);

                var cancelRequest = com.desafiotecnico.subscription.dto.request.SubscriptionCancelRequest.builder()
                                .reason("Too expensive")
                                .build();

                MvcResult cancelResult = mockMvc
                                .perform(post("/subscriptions/" + createdSubscription.getId() + "/cancel")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(cancelRequest)))
                                .andExpect(status().isOk())
                                .andReturn();

                var cancelResponse = objectMapper.readValue(cancelResult.getResponse().getContentAsString(),
                                com.desafiotecnico.subscription.dto.response.SubscriptionCancelResponse.class);

                assertEquals(createdSubscription.getId(), cancelResponse.getId().toString());
                assertEquals(request.getDataExpiracao(), cancelResponse.getActiveUntil().toString());
                org.junit.jupiter.api.Assertions.assertNotNull(cancelResponse.getCanceledAt());
        }

}
