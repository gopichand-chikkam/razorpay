package com.googlerman.razorpay.payment.repository;

import com.googlerman.razorpay.payment.dto.response.OrderResponse;
import com.googlerman.razorpay.payment.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
    OrderRecord findByMerchantIdAndReceipt(UUID merchantId,String receipt);

    Optional<OrderRecord> findByIdAndMerchantId(UUID orderId, UUID merchantId);
}
