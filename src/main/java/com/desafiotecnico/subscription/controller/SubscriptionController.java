package com.desafiotecnico.subscription.controller;

import com.desafiotecnico.subscription.dto.request.NewSignatureRequest;
import com.desafiotecnico.subscription.dto.request.SubscriptionCancelRequest;

import com.desafiotecnico.subscription.dto.response.SubscriptionResponse;
import com.desafiotecnico.subscription.mappers.SubscriptionMapper;
import com.desafiotecnico.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    private final SubscriptionMapper subscriptionMapper;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @RequestBody @Valid NewSignatureRequest request) {
        log.info("Requisição para criar assinatura para o usuário: {}", request.getUsuarioId());
        var subscription = subscriptionService.createSubscription(request);
        var response = subscriptionMapper.toSubscriptionResponse(subscription);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<com.desafiotecnico.subscription.dto.response.SubscriptionCancelResponse> cancelSubscription(
            @PathVariable UUID id,
            @RequestBody @Valid SubscriptionCancelRequest request) {
        log.info("Requisição para cancelar assinatura: {}", id);
        var subscription = subscriptionService.cancelSubscription(id, request.getReason());

        var response = com.desafiotecnico.subscription.dto.response.SubscriptionCancelResponse.builder()
                .id(subscription.getId())
                .status(subscription.getStatus().toString())
                .activeUntil(subscription.getDataExpiracao())
                .canceledAt(subscription.getCanceledAt())
                .build();

        return ResponseEntity.ok(response);
    }

}
