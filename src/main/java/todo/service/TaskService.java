package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import todo.model.AppException;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.TodoList;

public final class TaskService {
    private final MemoryData data;
    private final Session session;
    private final Clock clock;

    public TaskService(MemoryData data, Session session, Clock clock) {
        this.data = data;
        this.session = session;
        this.clock = clock;
    }

    /** Validate the selected list before accepting additional CLI fields. */
    public void verifyListAccess(long listId) {
        requireOwnedList(listId);
    }

    /** Return a read-only owned task for selection/confirmation. */
    public Task selectTask(long taskId) {
        return requireOwnedTask(taskId);
    }

    public Task selectEditableTask(long taskId) {
        Task task = requireOwnedTask(taskId);
        if (task.status() == TaskStatus.DONE) {
            throw new AppException("کار انجام‌شده قابل ویرایش نیست");
        }
        return task;
    }

    public long addTask(long listId, String rawTitle, Priority priority, Optional<DueDate> date) {
        requireOwnedList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        validateFields(priority, date);
        Task task = new Task(data.nextTaskId++, listId, title, priority, date, TaskStatus.PENDING);
        data.tasks.put(task.id(), task);
        return task.id();
    }

    public List<Task> viewTasks(long listId) {
        requireOwnedList(listId);
        return data.tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }

    public void editTask(long taskId, String rawTitle, Priority priority, Optional<DueDate> date) {
        Task task = selectEditableTask(taskId);
        TaskTitle title = new TaskTitle(rawTitle);
        validateFields(priority, date);
        Task updated = task.edit(title, priority, date);
        data.tasks.put(taskId, updated);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        Task task = requireOwnedTask(taskId);
        data.tasks.put(taskId, task.changeStatus(status));
    }

    public boolean deleteTask(long taskId, boolean confirmed) {
        requireOwnedTask(taskId);
        if (!confirmed) {
            return false;
        }
        data.tasks.remove(taskId);
        return true;
    }

    public List<OverdueTask> viewOverdue() {
        long userId = session.requireUserId();
        LocalDate today = LocalDate.now(clock);
        return data.tasks.values().stream()
                .filter(task -> data.lists.get(task.listId()).ownerId() == userId)
                .filter(task -> task.isOverdue(today))
                .sorted(Comparator.comparing((Task task) -> task.dueDate().orElseThrow().value())
                        .thenComparingLong(Task::id))
                .map(task -> new OverdueTask(task, data.lists.get(task.listId()).name().value()))
                .toList();
    }

    private TodoList requireOwnedList(long listId) {
        long userId = session.requireUserId();
        TodoList list = data.lists.get(listId);
        if (list == null || list.ownerId() != userId) {
            throw new AppException("مورد یافت نشد");
        }
        return list;
    }

    private Task requireOwnedTask(long taskId) {
        session.requireUserId();
        Task task = data.tasks.get(taskId);
        if (task == null) {
            throw new AppException("مورد یافت نشد");
        }
        requireOwnedList(task.listId());
        return task;
    }

    private void validateFields(Priority priority, Optional<DueDate> date) {
        if (priority == null) {
            throw new AppException("اولویت نامعتبر است");
        }
        if (date == null) {
            throw new AppException("مهلت نامعتبر است");
        }
        date.ifPresent(value -> value.validate(LocalDate.now(clock)));
    }
}
