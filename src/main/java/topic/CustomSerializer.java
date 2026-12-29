package topic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import model.ToDo;
import org.apache.kafka.common.serialization.Serializer;

public class CustomSerializer implements Serializer<ToDo> {
    private final ObjectMapper mapper = new ObjectMapper();

    public byte[] serialize(String topic, ToDo data) {
        try {
            return mapper.writeValueAsBytes(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize ToDo object", e);
        }
    }
}
