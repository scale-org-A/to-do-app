package repository;

import exception.ToDoNotFoundException;
import model.ToDo;
import org.jdbi.v3.core.Jdbi;

import java.util.List;

public class ToDoRepositoryImpl implements ToDoRepository {
    private final Jdbi jdbi;
    private static final String GET_ALL_TODOS_QUERY = "SELECT id, item, quantity, status FROM todolist";
    private static final String INSERT_TODO_QUERY = "INSERT INTO todolist (item, quantity, status) VALUES (:item, :quantity, :status)";
    private static final String DELETE_TODO_QUERY = "DELETE FROM todolist WHERE id = :id";
    private static final String UPDATE_TODO_QUERY = "UPDATE todolist SET item = :item, quantity = :quantity, status = :status WHERE id = :id";

    public ToDoRepositoryImpl(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    @Override
    public List<ToDo> getAllTodos() {
        return jdbi.withHandle(handle ->
            handle.createQuery(GET_ALL_TODOS_QUERY)
                    .map((rs, rowNum) -> new ToDo(
                            rs.getInt("id"),
                            rs.getString("item"),
                            rs.getInt("quantity"),
                            rs.getBoolean("status")
                    ))
                    .list()
        );
    }

    @Override
    public ToDo insertToDo(ToDo newToDo) {
        return jdbi.withHandle(handle ->
                handle.createUpdate(INSERT_TODO_QUERY)
                        .bind("item", newToDo.item())
                        .bind("quantity", newToDo.quantity())
                        .bind("status", newToDo.status())
                        .executeAndReturnGeneratedKeys("id")
                        .mapTo(Integer.class)
                        .findFirst()
                        .map(id -> new ToDo(id, newToDo.item(), newToDo.quantity(), newToDo.status()))
                        .get()
        );
    }

    @Override
    public void deleteToDoById(int id) throws ToDoNotFoundException {
        int affectedRows = jdbi.withHandle(handle ->
                handle.createUpdate(DELETE_TODO_QUERY)
                        .bind("id", id)
                        .execute()
                );

        if (affectedRows == 0) {
            throw new ToDoNotFoundException("ToDo with id " + id + " not found");
        }
    }

    @Override
    public ToDo updateToDoById(int id, ToDo newToDo) throws ToDoNotFoundException {
        int affectedRows =  jdbi.withHandle(handle ->
                handle.createUpdate(UPDATE_TODO_QUERY)
                        .bind("item", newToDo.item())
                        .bind("quantity", newToDo.quantity())
                        .bind("status", newToDo.status())
                        .bind("id", id)
                        .execute()
        );

        if (affectedRows == 0) {
            throw new ToDoNotFoundException("ToDo with id " + id + " not found");
        }

        return new ToDo(id, newToDo.item(), newToDo.quantity(), newToDo.status());
    }
}
