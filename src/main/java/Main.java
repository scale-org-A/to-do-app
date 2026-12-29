import com.fasterxml.jackson.databind.ObjectMapper;
import database.DataSourceFactory;
import database.JdbiFactory;
import exception.InvalidToDoException;
import exception.ToDoNotFoundException;
import io.javalin.Javalin;
import io.javalin.http.ContentType;
import io.javalin.http.HttpStatus;
import model.ToDo;
import redis.clients.jedis.JedisPooled;
import repository.ToDoRepository;
import repository.ToDoRepositoryImpl;
import topic.KafkaConsumerService;
import topic.KafkaProducerService;

import java.util.List;

public class Main {
    public static void handleEvent(ToDoRepository toDoRepository, KafkaProducerService producerService, ToDo event) throws InvalidToDoException {
        if (event.item() == null || event.item().isEmpty() ||
                event.quantity() == null || event.quantity() <= 0 ||
                event.status() == null || event.status()) {
            throw new InvalidToDoException("Invalid ToDo data");
        }
        event = toDoRepository.insertToDo(event);
        producerService.writeEvent(event);
    }

    public static void main(String[] args) {
        KafkaConsumerService consumerService = new KafkaConsumerService();
        KafkaProducerService producerService = new KafkaProducerService();

        DataSourceFactory dataSourceFactory = new DataSourceFactory();
        JdbiFactory jdbiFactory = new JdbiFactory(dataSourceFactory.createDataSource());
        ToDoRepository toDoRepository = new ToDoRepositoryImpl(jdbiFactory.createJdbi());

        JedisPooled jedis = new JedisPooled(System.getenv("REDIS_HOST"), Integer.parseInt(System.getenv("REDIS_PORT")));

        new Thread(() -> {
            while (true) {
                ToDo event = consumerService.readEvent();
                if (event != null) {
                    try {
                        handleEvent(toDoRepository, producerService, event);
                    } catch (InvalidToDoException e) {
                        throw new RuntimeException("Invalid ToDo object", e);
                    }
                    jedis.del("todos");
                    consumerService.commitOffset();
                }
            }
        }).start();

        Javalin app = Javalin.create();

        app.get("/todo", ctx -> {
            String cachedToDos = jedis.get("todos");
            if (cachedToDos != null) {
                ctx.header("X-Cache", "hit").result(cachedToDos).contentType(ContentType.APPLICATION_JSON);
            } else {
                List<ToDo> toDoList = toDoRepository.getAllTodos();
                jedis.set("todos", new ObjectMapper().writeValueAsString(toDoList));
                ctx.header("X-Cache", "miss").json(toDoList);
            }
        });

        app.post("/todo", ctx -> {
            ToDo newToDo = ctx.bodyAsClass(ToDo.class);
            if (newToDo.item() == null || newToDo.item().isEmpty() ||
                    newToDo.quantity() == null || newToDo.quantity() <= 0 ||
                    newToDo.status() == null || newToDo.status()) {
                throw new InvalidToDoException("Invalid ToDo data");
            }
            newToDo = toDoRepository.insertToDo(newToDo);
            producerService.writeEvent(newToDo);
            jedis.del("todos");
            ctx.status(HttpStatus.CREATED).json(newToDo);
        });

        app.delete("/todo/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            toDoRepository.deleteToDoById(id);
            jedis.del("todos");
            ctx.status(HttpStatus.NO_CONTENT);
        });

        app.put("/todo/{id}", ctx -> {
            int id = ctx.pathParamAsClass("id", Integer.class).get();
            ToDo newToDo = ctx.bodyAsClass(ToDo.class);
            if (newToDo.item() == null || newToDo.item().isEmpty() ||
                    newToDo.quantity() == null || newToDo.quantity() <= 0 ||
                    newToDo.status() == null) {
                throw new InvalidToDoException("Invalid ToDo data");
            }
            newToDo = toDoRepository.updateToDoById(id, newToDo);
            jedis.del("todos");
            ctx.json(newToDo);
        });

        app.exception(InvalidToDoException.class, (e, ctx) ->
            ctx.status(HttpStatus.BAD_REQUEST)
        );

        app.exception(ToDoNotFoundException.class, (e, ctx) ->
            ctx.status(HttpStatus.NOT_FOUND)
        );

        app.start(8080);
    }
}
