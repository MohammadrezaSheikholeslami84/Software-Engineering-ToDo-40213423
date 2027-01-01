package todo.repository.memory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.repository.DataAccessException;
import todo.repository.TaskRepository;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }

    @Override
    public Task insert(long listId, TaskTitle title, Priority priority, Optional<DueDate> date) {
        Task task = new Task(nextId, listId, title, priority, date, TaskStatus.PENDING);
        tasks.put(task.id(), task);
        nextId++;
        return task;
    }

    @Override
    public void replace(Task updated) {
        Task old = findById(updated.id()).orElseThrow(() -> new DataAccessException("Missing task"));
        if (old.listId() != updated.listId()) {
            throw new DataAccessException("List membership cannot change");
        }
        tasks.put(updated.id(), updated);
    }

    @Override
    public void delete(long id) {
        if (!tasks.containsKey(id)) {
            throw new DataAccessException("Task no longer exists");
        }
        tasks.remove(id);
    }
}
