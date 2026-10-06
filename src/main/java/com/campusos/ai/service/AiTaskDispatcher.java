package com.campusos.ai.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiTaskDispatcher {
    public static final String QUEUE = "campusos.ai.tasks";
    private final RabbitTemplate rabbitTemplate;
    private final AiTaskWorker worker;
    private final boolean rabbitEnabled;

    public AiTaskDispatcher(RabbitTemplate rabbitTemplate, AiTaskWorker worker,
                            @Value("${campusos.rabbitmq.enabled:false}") boolean rabbitEnabled) {
        this.rabbitTemplate = rabbitTemplate; this.worker = worker; this.rabbitEnabled = rabbitEnabled;
    }

    public void dispatch(Long taskId) {
        if (rabbitEnabled) rabbitTemplate.convertAndSend(QUEUE, taskId);
        else worker.processAsync(taskId);
    }
}
