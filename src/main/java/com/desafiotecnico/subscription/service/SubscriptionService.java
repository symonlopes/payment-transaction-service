package com.desafiotecnico.subscription.service;

import com.desafiotecnico.subscription.domain.Subscription;
import com.desafiotecnico.subscription.domain.SubscriptionStatus;
import com.desafiotecnico.subscription.dto.request.NewSignatureRequest;
import com.desafiotecnico.subscription.error.CodedException;
import com.desafiotecnico.subscription.mappers.SubscriptionMapper;
import com.desafiotecnico.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    private final SubscriptionMapper subscriptionMapper;

    @Transactional
    public Subscription createSubscription(NewSignatureRequest request) {
        log.info("Criando assinatura para o usuário {}", request.getUsuarioId());

        try {
            var subscription = subscriptionMapper.requestToSubscription(request);
            subscription.setPriceInCents(request.getPlano().getPriceInCents());
            return subscriptionRepository.saveAndFlush(subscription);
        } catch (DataIntegrityViolationException e) {
            throw new CodedException("ACTIVE_SUBSCRIPTION_EXISTS", "Usuário já possui uma assinatura ativa.");
        }
    }

    @Transactional
    public Subscription cancelSubscription(UUID subscriptionId, String reason) {
        log.info("Cancelando inscrição {}", subscriptionId);

        var subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        subscription.setAutoRenew(false);
        subscription.setCancelReason(reason);
        subscription.setCanceledAt(java.time.LocalDateTime.now());
        return subscriptionRepository.save(subscription);
    }

    @Transactional
    public void renewSubscription(UUID subscriptionId) {
        log.info("Renovando assinatura {}", subscriptionId);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + subscriptionId));

        LocalDate newExpirationDate;
        if (subscription.getDataExpiracao().isBefore(LocalDate.now())) {
            newExpirationDate = LocalDate.now().plusMonths(1);
        } else {
            newExpirationDate = subscription.getDataExpiracao().plusMonths(1);
        }

        subscription.setDataExpiracao(newExpirationDate);
        subscription.setLastRenewalDate(LocalDate.now());
        subscription.setStatus(SubscriptionStatus.ATIVA);

        subscriptionRepository.save(subscription);
        log.info("Assinatura {} renovada com sucesso. Nova validade: {}", subscriptionId, newExpirationDate);
    }
}
