package todo.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Immutable entity: updates replace the value while preserving its identity. */
public record Task(long id, long listId, TaskTitle title, Priority priority,
                   Optional<DueDate> dueDate, TaskStatus status) {
    public Task {
        if (id <= 0 || listId <= 0) {
            throw new IllegalArgumentException("Invalid task or list ID");
        }
        Objects.requireNonNull(title);
        Objects.requireNonNull(priority);
        Objects.requireNonNull(dueDate);
        Objects.requireNonNull(status);
    }

    /** Return the edited pending task; the caller must validate the date against today. */
    public Task edit(TaskTitle newTitle, Priority newPriority, Optional<DueDate> newDate) {
        if (status == TaskStatus.DONE) {
            throw new AppException("کار انجام‌شده قابل ویرایش نیست");
        }
        return new Task(id, listId, newTitle, newPriority, newDate, status);
    }

    /** Reject an unchanged status; preserve all other fields. */
    public Task changeStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new AppException("وضعیت نامعتبر است");
        }
        if (status == newStatus) {
            throw new AppException("کار در همین وضعیت قرار دارد");
        }
        return new Task(id, listId, title, priority, dueDate, newStatus);
    }

    public boolean isOverdue(LocalDate today) {
        return status == TaskStatus.PENDING
                && dueDate.map(date -> date.value().isBefore(today)).orElse(false);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Task task && id == task.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
