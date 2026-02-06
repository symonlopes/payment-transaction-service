package com.desafiotecnico.subscription.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestNewSubscriptionRequest {
    private String id;
    private String usuarioId;
    private String plano;
    private String dataInicio;
    private String dataExpiracao;
    private String status;
    private Integer priceInCents;
}
