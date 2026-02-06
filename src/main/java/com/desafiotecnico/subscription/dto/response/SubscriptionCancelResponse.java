package com.desafiotecnico.subscription.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class SubscriptionCancelResponse {

    private UUID id;

    private String status;

    @JsonProperty("activeUntil")
    private LocalDate activeUntil;

    @JsonProperty("canceledAt")
    private LocalDateTime canceledAt;
}
