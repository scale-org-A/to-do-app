package topic;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.ToDo;
import org.apache.kafka.common.serialization.Deserializer;

import java.io.IOException;

public class CustomDeserializer implements Deserializer<ToDo> {
    private final ObjectMapper mapper = new ObjectMapper();

    public ToDo deserialize(String topic, byte[] data) {
        try {
            return mapper.readValue(data, ToDo.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize ToDo object", e);
        }
    }
}
