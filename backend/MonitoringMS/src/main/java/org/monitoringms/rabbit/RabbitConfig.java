package org.monitoringms.rabbit;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  public static final String SYNC_EXCHANGE = "sync.topic.exchange";

  @Bean
  public TopicExchange syncExchange() {
    return new TopicExchange(SYNC_EXCHANGE, true, false);
  }

  @Bean
  public Jackson2JsonMessageConverter messageConverter() {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(
      ConnectionFactory connectionFactory,
      Jackson2JsonMessageConverter converter) {

    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(converter);
    return template;
  }

  @Bean
  public RabbitListenerContainerFactory<?> rabbitListenerContainerFactory(
      ConnectionFactory connectionFactory,
      Jackson2JsonMessageConverter messageConverter) {

    SimpleRabbitListenerContainerFactory factory =
        new SimpleRabbitListenerContainerFactory();

    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(messageConverter);

    return factory;
  }
  @Bean
  public Queue deviceSyncQueue() {
    return QueueBuilder.durable("sync.device.queue").build();
  }

  @Bean
  public Binding bindDeviceQueue(Queue deviceSyncQueue, TopicExchange syncExchange) {
    return BindingBuilder.bind(deviceSyncQueue)
        .to(syncExchange)
        .with("device.*");
  }

  @Bean
  public Queue overconsumptionQueue() {
    return QueueBuilder.durable("sync.overconsumption.queue").build();
  }

  @Bean
  public Binding bindOverconsumptionQueue(
      Queue overconsumptionQueue,
      TopicExchange syncExchange
  ) {
    return BindingBuilder
        .bind(overconsumptionQueue)
        .to(syncExchange)
        .with("overconsumption");
  }

}
