package com.example.springbootkafkaexample.audit;

import com.example.springbootkafkaexample.audit.config.KafkaConsumerConfig;
import com.example.springbootkafkaexample.audit.config.KafkaProducerConfig;
import org.apache.kafka.clients.CommonClientConfigs;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaConfigEnvironmentTest {

    @Test
    void producerFactoryUsesPropertiesFromEnvironment() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.kafka.bootstrap-servers", "producer-broker:9093")
                .withProperty("spring.kafka.producer.acks", "1")
                .withProperty("spring.kafka.producer.retries", "7")
                .withProperty("spring.kafka.producer.properties[max.in.flight.requests.per.connection]", "2")
                .withProperty("spring.kafka.producer.key-serializer", "key.serializer")
                .withProperty("spring.kafka.producer.value-serializer", JacksonJsonSerializer.class.getName())
                .withProperty("spring.kafka.security.protocol", "SSL");

        var properties = new KafkaProducerConfig(environment)
                .producerFactory()
                .getConfigurationProperties();

        assertThat(properties)
                .containsEntry(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "producer-broker:9093")
                .containsEntry(ProducerConfig.ACKS_CONFIG, "1")
                .containsEntry(ProducerConfig.RETRIES_CONFIG, 7)
                .containsEntry(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 2)
                .containsEntry(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "key.serializer")
                .containsEntry(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class.getName())
                .containsEntry(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SSL");
    }

    @Test
    void consumerFactoryUsesPropertiesFromEnvironment() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.kafka.bootstrap-servers", "consumer-broker:9094")
                .withProperty("spring.kafka.consumer.group-id", "profile-consumer")
                .withProperty("spring.kafka.consumer.auto-offset-reset", "earliest")
                .withProperty("spring.kafka.consumer.session-timeout", "45000")
                .withProperty("spring.kafka.consumer.heartbeat-interval", "15000")
                .withProperty("spring.kafka.consumer.enable-auto-commit", "true")
                .withProperty("spring.kafka.consumer.auto-commit-interval", "2500")
                .withProperty("spring.kafka.consumer.key-deserializer", "key.deserializer")
                .withProperty("spring.kafka.consumer.value-deserializer", JacksonJsonDeserializer.class.getName())
                .withProperty("spring.kafka.security.protocol", "SASL_SSL");

        var properties = new KafkaConsumerConfig(environment)
                .consumerFactory()
                .getConfigurationProperties();

        assertThat(properties)
                .containsEntry(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "consumer-broker:9094")
                .containsEntry(ConsumerConfig.GROUP_ID_CONFIG, "profile-consumer")
                .containsEntry(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")
                .containsEntry(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, 45000)
                .containsEntry(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, 15000)
                .containsEntry(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true)
                .containsEntry(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 2500)
                .containsEntry(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "key.deserializer")
                .containsEntry(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                        JacksonJsonDeserializer.class.getName())
                .containsEntry(JacksonJsonDeserializer.VALUE_DEFAULT_TYPE,
                        "com.example.springbootkafkaexample.audit.model.WishlistAudit")
                .containsEntry(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL");
    }
}
