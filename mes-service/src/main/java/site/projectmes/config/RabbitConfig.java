package site.projectmes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "mes.topic";

    @Bean
    public TopicExchange mesTopic() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue serialScanQueue() {
        return new Queue("mes.serial.scan", true);
    }

    @Bean
    public Queue stockAlertQueue() {
        return new Queue("mes.stock.alert", true);
    }

    @Bean
    public Binding serialScanBinding(TopicExchange mesTopic, Queue serialScanQueue) {
        return BindingBuilder.bind(serialScanQueue).to(mesTopic).with("serial.scan");
    }

    @Bean
    public Binding stockAlertBinding(TopicExchange mesTopic, Queue stockAlertQueue) {
        return BindingBuilder.bind(stockAlertQueue).to(mesTopic).with("stock.alert");
    }

    @Bean
    public BeanPostProcessor rabbitAdminCustomizer() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (bean instanceof RabbitAdmin admin) {
                    admin.setIgnoreDeclarationExceptions(true);
                }
                return bean;
            }
        };
    }
}
