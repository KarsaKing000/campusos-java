package com.campusos.ai.config;

import com.campusos.ai.service.AiTaskDispatcher;
import com.campusos.ai.service.AiTaskWorker;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
@ConditionalOnProperty(name = "campusos.rabbitmq.enabled", havingValue = "true")
public class RabbitAiTaskConfiguration {
    @Bean
    Queue aiTaskQueue() { return new Queue(AiTaskDispatcher.QUEUE, true); }

    @Bean
    AiTaskRabbitConsumer aiTaskRabbitConsumer(AiTaskWorker worker) { return new AiTaskRabbitConsumer(worker); }

    public static class AiTaskRabbitConsumer {
        private final AiTaskWorker worker;
        public AiTaskRabbitConsumer(AiTaskWorker worker) { this.worker = worker; }
        @RabbitListener(queues = AiTaskDispatcher.QUEUE)
        public void consume(Long taskId) { worker.process(taskId); }
    }
}
