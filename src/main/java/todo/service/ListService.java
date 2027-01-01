package todo.service;

import java.util.List;
import todo.model.AppException;
import todo.model.ListName;
import todo.model.TaskStatus;
import todo.model.TodoList;

public final class ListService {
    private final MemoryData data;
    private final Session session;

    public ListService(MemoryData data, Session session) {
        this.data = data;
        this.session = session;
    }

    public long createList(String rawName) {
        long userId = session.requireUserId();
        ListName name = new ListName(rawName);
        if (data.lists.values().stream()
                .anyMatch(list -> list.ownerId() == userId && list.name().equals(name))) {
            throw new AppException("نام فهرست تکراری است");
        }
        TodoList list = new TodoList(data.nextListId++, userId, name);
        data.lists.put(list.id(), list);
        return list.id();
    }

    public List<ListSummary> viewLists() {
        long userId = session.requireUserId();
        return data.lists.values().stream().filter(list -> list.ownerId() == userId)
                .map(list -> new ListSummary(list.id(), list.name().value(),
                        data.tasks.values().stream().filter(task -> task.listId() == list.id()
                                && task.status() == TaskStatus.PENDING).count()))
                .toList();
    }

    public void deleteList(long listId) {
        long userId = session.requireUserId();
        TodoList list = data.lists.get(listId);
        if (list == null || list.ownerId() != userId) {
            throw new AppException("مورد یافت نشد");
        }
        if (data.tasks.values().stream().anyMatch(task -> task.listId() == listId)) {
            throw new AppException("فهرست خالی نیست");
        }
        data.lists.remove(listId);
    }
}
