package com.desafiotecnico.subscription.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentTransactionEnqueueResponse {
    private Integer enqueuedTransactionsCount;
}
