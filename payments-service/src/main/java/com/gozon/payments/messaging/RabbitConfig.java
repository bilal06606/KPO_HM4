package com.gozon.payments.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    @Bean
    public Queue paymentsRequestQueue() {
        return new Queue("payments.request", true);
    }

    @Bean
    public Queue paymentsResultQueue() {
        return new Queue("payments.result", true);
    }
}
