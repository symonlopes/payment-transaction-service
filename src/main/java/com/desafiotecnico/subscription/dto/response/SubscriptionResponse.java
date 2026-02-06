package com.desafiotecnico.subscription.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class SubscriptionResponse {

    private UUID id;

    @JsonProperty("usuarioId")
    private UUID usuarioId;

    @JsonProperty("plano")
    private String plano;

    @JsonProperty("dataInicio")
    private LocalDate dataInicio;

    @JsonProperty("dataExpiracao")
    private LocalDate dataExpiracao;

    @JsonProperty("priceInCents")
    private Integer priceInCents;

    @JsonProperty("autoRenew")
    private Boolean autoRenew;

    private String status;
}
