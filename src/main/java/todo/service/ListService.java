package todo.service;

import java.util.List;
import todo.model.AppException;
import todo.model.ListName;
import todo.model.TaskStatus;
import todo.model.TodoList;
import todo.repository.TodoListRepository;
import todo.repository.TaskRepository;

public final class ListService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final Session session;

    public ListService(TodoListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public long createList(String rawName) {
        long userId = session.requireUserId();
        ListName name = new ListName(rawName);
        if (lists.findByOwner(userId).stream().anyMatch(list -> list.name().equals(name))) {
            throw new AppException("نام فهرست تکراری است");
        }
        TodoList list = lists.insert(userId, name);
        return list.id();
    }

    public List<ListSummary> viewLists() {
        long userId = session.requireUserId();
        return lists.findByOwner(userId).stream()
                .map(list -> new ListSummary(list.id(), list.name().value(),
                        tasks.findByList(list.id()).stream().filter(task -> task.status() == TaskStatus.PENDING).count()))
                .toList();
    }

    public void deleteList(long listId) {
        long userId = session.requireUserId();
        lists.findById(listId).filter(list -> list.ownerId() == userId)
                .orElseThrow(() -> new AppException("مورد یافت نشد"));
        if (!tasks.findByList(listId).isEmpty()) {
            throw new AppException("فهرست خالی نیست");
        }
        lists.delete(listId);
    }
}
