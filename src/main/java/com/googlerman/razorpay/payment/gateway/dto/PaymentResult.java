package com.googlerman.razorpay.payment.gateway.dto;

public sealed interface PaymentResult permits PaymentResult.Pending, PaymentResult.Failure {

   public record Pending(String registrationReference)implements PaymentResult{};
    public  record Failure(String errorCode,String errorDescription)implements  PaymentResult{};
}
