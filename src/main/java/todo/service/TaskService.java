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
import todo.repository.TodoListRepository;
import todo.repository.TaskRepository;

public final class TaskService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public TaskService(TodoListRepository lists, TaskRepository tasks, Session session, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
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
        Task task = tasks.insert(listId, title, priority, date);
        return task.id();
    }

    public List<Task> viewTasks(long listId) {
        requireOwnedList(listId);
        return tasks.findByList(listId);
    }

    public void editTask(long taskId, String rawTitle, Priority priority, Optional<DueDate> date) {
        Task task = selectEditableTask(taskId);
        TaskTitle title = new TaskTitle(rawTitle);
        validateFields(priority, date);
        Task updated = task.edit(title, priority, date);
        tasks.replace(updated);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        Task task = requireOwnedTask(taskId);
        tasks.replace(task.changeStatus(status));
    }

    public boolean deleteTask(long taskId, boolean confirmed) {
        requireOwnedTask(taskId);
        if (!confirmed) {
            return false;
        }
        tasks.delete(taskId);
        return true;
    }

    public List<OverdueTask> viewOverdue() {
        long userId = session.requireUserId();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(userId).stream()
                .flatMap(list -> tasks.findByList(list.id()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(task, list.name().value())))
                .sorted(Comparator.comparing((OverdueTask item) -> item.task().dueDate().orElseThrow().value())
                        .thenComparingLong(item -> item.task().id()))
                .toList();
    }

    private TodoList requireOwnedList(long listId) {
        long userId = session.requireUserId();
        return lists.findById(listId).filter(list -> list.ownerId() == userId)
                .orElseThrow(() -> new AppException("مورد یافت نشد"));
    }

    private Task requireOwnedTask(long taskId) {
        session.requireUserId();
        Task task = tasks.findById(taskId).orElseThrow(() -> new AppException("مورد یافت نشد"));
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
