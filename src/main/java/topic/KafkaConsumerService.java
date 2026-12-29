package topic;

import model.ToDo;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

public class KafkaConsumerService {
    private final KafkaConsumer<String, ToDo> consumer;

    public KafkaConsumerService() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, System.getenv("KAFKA_SERVER"));
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "todoapp-group");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false"); // To prevent data loss by committing the offset only after processing the messages using commmitSync()
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1); // To prevent data loss by accepting only one record per poll
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, CustomDeserializer.class.getName());
        consumer = new KafkaConsumer<>(props);

        consumer.subscribe(List.of("kafka-read-topic"));
    }

    public ToDo readEvent() {
        ConsumerRecords<String, ToDo> records = consumer.poll(Duration.ofMillis(1000));
        for (ConsumerRecord<String, ToDo> record: records) {
            return record.value();
        }
        return null;
    }

    public void commitOffset() {
        consumer.commitSync();
    }
}
