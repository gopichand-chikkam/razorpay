package com.googlerman.razorpay.payment.controller;

import com.googlerman.razorpay.payment.dto.request.PaymentInitRequest;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/order")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
     UUID merchantId= UUID.randomUUID();
    @PostMapping("/intiate")
    public ResponseEntity<PaymentResponse> initiatePayment(@RequestBody PaymentInitRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(request,merchantId));
    }

    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<PaymentResponse>capture(@PathVariable UUID paymentId){
        return ResponseEntity.ok(paymentService.capture(merchantId,paymentId));
    }
}
