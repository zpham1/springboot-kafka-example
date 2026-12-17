package com.example.springbootkafkaexample.audit.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.CommonClientConfigs;
import com.example.springbootkafkaexample.audit.model.WishlistAudit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaProducerConfig {
    private final Environment env;

    public KafkaProducerConfig(Environment env) {
        this.env = env;
    }

    @Bean
    public ProducerFactory<String, WishlistAudit> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, env.getRequiredProperty("spring.kafka.bootstrap-servers"));
        props.put(ProducerConfig.ACKS_CONFIG, env.getRequiredProperty("spring.kafka.producer.acks"));
        props.put(ProducerConfig.RETRIES_CONFIG, env.getRequiredProperty("spring.kafka.producer.retries", Integer.class));
        props.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, env.getRequiredProperty("spring.kafka.producer.properties[max.in.flight.requests.per.connection]", Integer.class));
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, env.getRequiredProperty("spring.kafka.producer.key-serializer"));
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, env.getRequiredProperty("spring.kafka.producer.value-serializer"));
        props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, env.getRequiredProperty("spring.kafka.security.protocol"));

        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, WishlistAudit> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
