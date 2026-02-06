package com.desafiotecnico.subscription.producers;

import com.desafiotecnico.subscription.config.RabbitMQConfig;
import com.desafiotecnico.subscription.dto.event.SubscriptionCancelEvent;
import com.desafiotecnico.subscription.dto.event.PaymentTransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RabbitSubscriptionRenewalProducer implements SubscriptionRenewalProducer {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void sendRenewalStart(PaymentTransactionEvent event) {
        log.info("Enviando mensagem de início de renovação para assinatura {} via RabbitMQ", event.getSubscriptionId());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_SUBSCRIPTION,
                RabbitMQConfig.QUEUE_SUBSCRIPTION_RENEWAL_START, event);
    }

    @Override
    public void sendRenewalStart(PaymentTransactionEvent event, long delayMs) {
        log.info("Enviando mensagem de início de renovação para assinatura {} via RabbitMQ com atraso de {}ms",
                event.getSubscriptionId(), delayMs);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_SUBSCRIPTION,
                RabbitMQConfig.QUEUE_SUBSCRIPTION_RENEWAL_START, event, message -> {
                    message.getMessageProperties().setHeader("x-delay", delayMs);
                    return message;
                });
    }

    @Override
    public void sendCancelSubscription(SubscriptionCancelEvent event) {
        log.info("Enviando mensagem de cancelamento de assinatura para assinatura {} via RabbitMQ",
                event.getSubscriptionId());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_SUBSCRIPTION, RabbitMQConfig.QUEUE_SUBSCRIPTION_CANCEL,
                event);
    }

    @Override
    public void sendCancelTransaction(com.desafiotecnico.subscription.dto.event.TransactionCancelEvent event) {
        log.info("Enviando mensagem de cancelamento de transação para transação {} via RabbitMQ",
                event.getTransactionId());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_SUBSCRIPTION,
                RabbitMQConfig.QUEUE_PAYMENT_TRANSACTION_CANCEL, event);
    }

}
