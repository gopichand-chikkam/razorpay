package com.googlerman.razorpay.payment.processor.dto;

public sealed interface PaymentProcessorResponse permits PaymentProcessorResponse.Failure, PaymentProcessorResponse.Pending, PaymentProcessorResponse.Success {

    record Success(String bankReference, String redirectRef) implements PaymentProcessorResponse {
    }


    record Pending(String registrationReference) implements PaymentProcessorResponse {
    }


    record Failure(String errorCode, String errorDescription) implements PaymentProcessorResponse {
    }


}
