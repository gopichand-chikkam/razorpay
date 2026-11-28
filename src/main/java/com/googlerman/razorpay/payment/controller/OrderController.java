package com.googlerman.razorpay.payment.controller;

import com.googlerman.razorpay.payment.dto.request.OrderRequest;
import com.googlerman.razorpay.payment.dto.response.OrderResponse;
import com.googlerman.razorpay.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;


    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest){
        UUID merchantId= orderRequest.merchantId();//Todo change this merchantId from merchant context ApiKey
        return ResponseEntity.ok(orderService.createOrder(orderRequest,merchantId));
    }

}
