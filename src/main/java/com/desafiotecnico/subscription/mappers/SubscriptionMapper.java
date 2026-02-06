package com.desafiotecnico.subscription.mappers;

import com.desafiotecnico.subscription.domain.Subscription;
import com.desafiotecnico.subscription.dto.request.NewSignatureRequest;
import com.desafiotecnico.subscription.dto.response.SubscriptionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    SubscriptionResponse toSubscriptionResponse(Subscription subscription);

    Subscription requestToSubscription(NewSignatureRequest request);

}
