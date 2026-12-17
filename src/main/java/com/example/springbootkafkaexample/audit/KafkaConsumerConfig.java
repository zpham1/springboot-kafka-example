package com.example.springbootkafkaexample.audit;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.CommonClientConfigs;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {
    private final Environment env;

    public KafkaConsumerConfig(Environment env) {
        this.env = env;
    }

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, env.getRequiredProperty("spring.kafka.bootstrap-servers"));
        props.put(ConsumerConfig.GROUP_ID_CONFIG, env.getRequiredProperty("spring.kafka.consumer.group-id"));
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, env.getRequiredProperty("spring.kafka.consumer.auto-offset-reset"));
        props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, env.getRequiredProperty("spring.kafka.consumer.session-timeout", Integer.class));
        props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, env.getRequiredProperty("spring.kafka.consumer.heartbeat-interval", Integer.class));
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, env.getRequiredProperty("spring.kafka.consumer.enable-auto-commit", Boolean.class));
        props.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, env.getRequiredProperty("spring.kafka.consumer.auto-commit-interval", Integer.class));
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, env.getRequiredProperty("spring.kafka.consumer.key-deserializer"));
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, env.getRequiredProperty("spring.kafka.consumer.value-deserializer"));
        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, env.getRequiredProperty("spring.kafka.security.protocol"));

        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}
