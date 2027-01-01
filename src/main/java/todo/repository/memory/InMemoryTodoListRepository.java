package todo.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.ListName;
import todo.model.TodoList;
import todo.repository.DataAccessException;
import todo.repository.TodoListRepository;

public final class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TodoList> findByOwner(long ownerId) {
        return lists.values().stream().filter(list -> list.ownerId() == ownerId).toList();
    }

    @Override
    public TodoList insert(long ownerId, ListName name) {
        if (findByOwner(ownerId).stream().anyMatch(list -> list.name().equals(name))) {
            throw new DataAccessException("Duplicate list name for owner");
        }
        TodoList list = new TodoList(nextId, ownerId, name);
        lists.put(list.id(), list);
        nextId++;
        return list;
    }

    @Override
    public void delete(long id) {
        if (!lists.containsKey(id)) {
            throw new DataAccessException("List no longer exists");
        }
        lists.remove(id);
    }
}
