package com.desafiotecnico.subscription.utils;

import java.time.LocalDate;
import java.util.UUID;

import com.desafiotecnico.subscription.dto.TestNewSubscriptionRequest;

public class SubscriptionTestUtils {

    public static TestNewSubscriptionRequest createValidRequest() {
        return TestNewSubscriptionRequest.builder()
                .id(UUID.randomUUID().toString())
                .usuarioId(UUID.randomUUID().toString())
                .plano("PREMIUM")
                .priceInCents(3990)
                .dataInicio(LocalDate.now().toString())
                .dataExpiracao(LocalDate.now().plusMonths(12).toString())
                .status("ATIVA")
                .build();
    }

}
