package com.desafiotecnico.subscription.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {

    @Id
    private UUID id;

    private UUID usuarioId;

    private String plano;

    /*
     * Essencial desacoplar o status da assinatura da intenção de renovação,
     * permitindo
     * que uma conta seja cancelada, mas o acesso e utilização permaneçam ativos.
     */
    @Column(name = "auto_renew", nullable = false)
    @Builder.Default
    private Boolean autoRenew = true;

    @Column(name = "price_in_cents")
    private Integer priceInCents;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_expiracao")
    private LocalDate dataExpiracao;

    @Column(name = "last_renewal_date")
    private LocalDate lastRenewalDate;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(name = "canceled_at")
    private java.time.LocalDateTime canceledAt;

}
