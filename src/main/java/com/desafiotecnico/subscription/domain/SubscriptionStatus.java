package com.desafiotecnico.subscription.domain;

/*
Reflete a saúde financeira/administrativa da assinatura, não necessariamente o acesso.
 */
public enum SubscriptionStatus {
    ATIVA,
    PAST_DUE, // Tentativa de renovação falhou (estágio das 3 tentativas ).
    CANCELLED // O usuário cancelou (ou foi cancelado pelo sistema após as falhas).
}
