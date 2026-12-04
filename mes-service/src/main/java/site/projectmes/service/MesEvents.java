package site.projectmes.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import site.projectmes.config.RabbitConfig;

@Slf4j
@Component
@RequiredArgsConstructor
public class MesEvents {
    private final RabbitTemplate rabbitTemplate;

    public void publish(String routingKey, Object payload) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, routingKey, payload);
        } catch (Exception ex) {
            log.warn("消息未投递 {}: {}", routingKey, ex.getMessage());
        }
    }
}
