package com.bank.cards.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

/**
 * Настройки надёжности консюмеров Kafka.
 */
@Configuration
public class KafkaConsumerConfig {

    public static final String DLT_TOPIC = "card-events.DLT";

    private final KafkaProperties kafkaProperties;

    public KafkaConsumerConfig(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    /**
     * Ошибки обработки событий (например, нарушение ограничений БД):
     * две повторные попытки с интервалом 500 мс, после третьей неудачи
     * сообщение пропускается с записью в лог.
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(500L, 2L));
    }

    /**
     * Шаблон для отправки нечитаемых сообщений в DLT-топик (значение строкой).
     * Создаётся вручную, а не как бин: лишний бин KafkaTemplate
     * отключает авто-конфигурацию KafkaTemplate от Spring Boot.
     */
    public static KafkaTemplate<String, String> createDltTemplate(KafkaProperties kafkaProperties) {
        Map<String, Object> producerProps = kafkaProperties.buildProducerProperties();
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));
    }
}
