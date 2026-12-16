package com.googlerman.razorpay.payment.controller;

import com.googlerman.razorpay.payment.dto.request.OrderRequest;
import com.googlerman.razorpay.payment.dto.response.OrderResponse;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UUID merchantId = UUID.fromString("c57ab0d6-b0ba-4279-aaf7-1c037ba4da33");//Todo change this merchantId from merchant context ApiKey


    @PostMapping("/createOrder")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        //UUID merchantId = orderRequest.merchantId();//Todo change this merchantId from merchant context ApiKey
        return ResponseEntity.ok(orderService.createOrder(orderRequest, merchantId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getByOrderId(@PathVariable UUID orderId) {

        return ResponseEntity.ok(orderService.getById(merchantId, orderId));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID orderId) {

        return ResponseEntity.ok(orderService.cancel(merchantId, orderId));
    }

    @GetMapping("/allPayments/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getAllPaymentsByOrderID(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.listPayments(merchantId, orderId));
    }


}
