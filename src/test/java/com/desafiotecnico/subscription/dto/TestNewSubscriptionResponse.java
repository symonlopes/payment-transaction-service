package com.desafiotecnico.subscription.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestNewSubscriptionResponse {
    private String id;
    private String usuarioId;
    private String plano;
    private String dataInicio;
    private String dataExpiracao;
    private Integer priceInCents;
    private Boolean autoRenew;
    private String status;
}
