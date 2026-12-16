package com.googlerman.razorpay.payment.simulator;

import com.googlerman.razorpay.common.enums.ChaosMode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "payment.simulator")
@Getter
@Setter

public class SimulatorConfig {

      public Integer pollIntervals = 2000;
    public ChaosMode chaosMode =ChaosMode.FAILED;
    public Map<String,MethodSimulatorConfig>methods = new HashMap<>();


     @Getter
     @Setter
     @Component
    public static class MethodSimulatorConfig{

         private Integer minDelaySeconds =1;
         private Integer maxDelaySeconds =5;
         private Integer successRate = 80;

    }
}
