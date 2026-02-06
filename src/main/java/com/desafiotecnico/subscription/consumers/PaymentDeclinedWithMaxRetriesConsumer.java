package com.desafiotecnico.subscription.consumers;

import com.desafiotecnico.subscription.config.RabbitMQConfig;
import com.desafiotecnico.subscription.domain.SubscriptionStatus;
import com.desafiotecnico.subscription.dto.event.PaymentDeclinedWithMaxRetriesEvent;
import com.desafiotecnico.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentDeclinedWithMaxRetriesConsumer {

    private final SubscriptionRepository subscriptionRepository;

    @Value("${cancel.subscription.on.max.retries}")
    private boolean cancelSubscriptionOnMaxRetries;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PAYMENT_DECLINED_WITH_MAX_RETRIES)
    @Transactional
    public void handlePaymentDeclined(PaymentDeclinedWithMaxRetriesEvent event) {
        log.info("Recebido evento de pagamento recusado com max retries para assinatura: {}",
                event.getSubscriptionId());

        var subscription = subscriptionRepository.findById(event.getSubscriptionId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Assinatura não encontrada: " + event.getSubscriptionId()));

        if (cancelSubscriptionOnMaxRetries) {
            log.warn("Alterando status da assinatura {} para CANCELLED. Motivo: {}", subscription.getId(),
                    event.getReason());
            subscription.setCancelReason("Número máximo de tentativas de pagamento atingido.");
            subscription.setStatus(SubscriptionStatus.CANCELLED);
        } else {
            subscription.setStatus(SubscriptionStatus.PAST_DUE);
        }
        subscriptionRepository.save(subscription);
    }
}
