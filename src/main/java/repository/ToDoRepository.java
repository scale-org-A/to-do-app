package repository;

import exception.ToDoNotFoundException;
import model.ToDo;

import java.util.List;

public interface ToDoRepository {
    List<ToDo> getAllTodos();
    ToDo insertToDo(ToDo newToDo);
    void deleteToDoById(int id) throws ToDoNotFoundException;
    ToDo updateToDoById(int id, ToDo newToDo) throws ToDoNotFoundException;
}
