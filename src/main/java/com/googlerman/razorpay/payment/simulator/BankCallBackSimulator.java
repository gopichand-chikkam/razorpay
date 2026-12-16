package com.googlerman.razorpay.payment.simulator;


import com.googlerman.razorpay.common.enums.ChaosMode;
import com.googlerman.razorpay.common.enums.PaymentStatus;
import com.googlerman.razorpay.common.utils.Randomizer;
import com.googlerman.razorpay.payment.dto.response.PaymentResponse;
import com.googlerman.razorpay.payment.entity.Payment;
import com.googlerman.razorpay.payment.repository.PaymentRepository;
import com.googlerman.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@EnableScheduling
@Component
public class BankCallBackSimulator {
    private final PaymentRepository paymentRepository;
    private final SimulatorConfig simulatorConfig;
    private final SimulatorConfig.MethodSimulatorConfig methodSimulatorConfig;
    private final PaymentService paymentService;

     @Scheduled(fixedDelayString = "5000")
    public void processCallBacks() {

        LocalDateTime globalWindow = LocalDateTime.now().minusSeconds(1);

        List<Payment> authorizingPayments = paymentRepository.findByPaymentStatusAndCreatedAtBefore(PaymentStatus.AUTHORIZING, globalWindow);

        log.info("Simulating payments {} payments",authorizingPayments.size());

        for (Payment payment : authorizingPayments) {
            simulateCallBack(payment);
        }
    }

    void simulateCallBack(Payment payment) {
        LocalDateTime dueAt = dueAt(payment, methodSimulatorConfig);
        if (LocalDateTime.now().isBefore(dueAt)) {
            return;
        }
        switch (simulatorConfig.chaosMode) {
            case FAILED -> resolve(payment, false); //all failed
            case SUCCESS -> resolve(payment, true);//all success
            case TIMEOUT -> log.debug("Bank Callback Simulator: Payment Timed out");
            case NORMAL, SLOW -> resolve(payment, shouldApprove(payment, methodSimulatorConfig));
        }
    }

    public void resolve(Payment payment, boolean approve) {
        if (approve) {
            String bankRef = "SIM_BANK_REF" + Randomizer.getRandomSecretKey(8);
            paymentService.resolveAuthorization(payment.getId(), true, bankRef, null, null);
        } else {
            paymentService.resolveAuthorization(payment.getId(), false, null, "SIM_BANK_ERROR_CODE", "Simulated Bank Declined");
        }
    }

    private LocalDateTime dueAt(Payment payment, SimulatorConfig.MethodSimulatorConfig methodSimulatorConfig) {
        int range = methodSimulatorConfig.getMaxDelaySeconds() - methodSimulatorConfig.getMinDelaySeconds();
        int delay = methodSimulatorConfig.getMinDelaySeconds() + Math.abs(payment.getId().hashCode()) % (range + 1);
        if (simulatorConfig.chaosMode == ChaosMode.SLOW) {
            delay = delay * 2;
        }

        return payment.getCreatedAt().plusSeconds(delay);

    }

    private boolean shouldApprove(Payment payment, SimulatorConfig.MethodSimulatorConfig methodSimulatorConfig) {
        int bucket = payment.getId().hashCode() % 100;
        return bucket < methodSimulatorConfig.getSuccessRate();
    }




}
