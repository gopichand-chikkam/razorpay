package com.googlerman.razorpay.operations;

import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class SettlementPaymentId {

    private UUID settlementId;
    private UUID paymentId;
}
