package com.googlerman.razorpay.payment.processor.dto;

public sealed interface PaymentProcessorResponse permits PaymentProcessorResponse.Failure,PaymentProcessorResponse.Pending,PaymentProcessorResponse.Success {

    record Success() implements PaymentProcessorResponse {
    }



    record Pending() implements PaymentProcessorResponse {
    }



    record Failure() implements PaymentProcessorResponse {
    }


}
