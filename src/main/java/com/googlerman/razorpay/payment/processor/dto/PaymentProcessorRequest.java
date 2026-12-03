package com.googlerman.razorpay.payment.processor.dto;

import com.googlerman.razorpay.common.entity.Money;
import com.googlerman.razorpay.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentProcessorRequest(UUID paymentId,UUID processingID,PaymentMethod method, Money amount, Map<String,Object> methodDetails,String pan,String expiry)


{
    public static PaymentProcessorRequest card(UUID paymentId,Money amount,Map<String,Object>methodDetails,String pan,String expiry){
        return new  PaymentProcessorRequest(paymentId,UUID.randomUUID(),PaymentMethod.CARD,amount,methodDetails, pan,expiry);
    }

    public static PaymentProcessorRequest nonCard(UUID paymentId,PaymentMethod method,Money amount,Map<String,Object>methodDetails){
        return new  PaymentProcessorRequest(paymentId,UUID.randomUUID(),method,amount,methodDetails, null,null);
    }
}
