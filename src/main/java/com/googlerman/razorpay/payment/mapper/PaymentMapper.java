package com.googlerman.razorpay.payment.mapper;

import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;


import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "orderId",source = "order.id")
    PaymentResponse toResponse(Payment payment);

    @Mapping(target = "orderId",source = "order.id")
    List<PaymentResponse> toResponse(List<Payment>payments);
}
