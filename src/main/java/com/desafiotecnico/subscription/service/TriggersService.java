package com.desafiotecnico.subscription.service;

import com.desafiotecnico.subscription.dto.event.PaymentTransactionEvent;
import com.desafiotecnico.subscription.producers.SubscriptionRenewalProducer;
import com.desafiotecnico.subscription.repository.PaymentTransactionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TriggersService {

        private final SubscriptionRenewalProducer subscriptionRenewalProducer;
        private final PaymentTransactionRepository paymentTransactionRepository;

        @Transactional
        public int generatePaymentTransactions(LocalDate dateToProcess) {
                log.info("Gerando transações de pagamento no banco de dados para hoje.");
                int subscriptionsCount = paymentTransactionRepository.generatePaymentTransactions();
                log.info("Transações de pagamento geradas pelo banco de dados: {}", subscriptionsCount);
                return subscriptionsCount;
        }

        @Transactional
        public int enqueuePaymentTransactionsV2(int limit, LocalDate dateToProcess) {

                log.info("Disparando enfileiramento de transações de pagamento abertas, limite: {}", limit);
                var openPaymentTransactions = paymentTransactionRepository.findPaymentTransactionsForEnqueue(limit);
                log.info("{} transações em aberto serão enviadas para fila.", openPaymentTransactions.size());

                openPaymentTransactions.forEach(pt -> {
                        subscriptionRenewalProducer.sendRenewalStart(
                                        PaymentTransactionEvent.builder()
                                                        .subscriptionId(pt.getSubscription().getId())
                                                        .transactionId(pt.getId())
                                                        .priceInCents(pt.getPriceInCents())
                                                        .build());
                });

                return openPaymentTransactions.size();

        }
}