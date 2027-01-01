package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskTitle;

public interface TaskRepository {
    /** Find by ID; absent returns empty, access failure throws DataAccessException. */
    Optional<Task> findById(long id);

    /**
     * Return a detached immutable snapshot of tasks in the list, sorted by ascending ID.
     * A successful query with no tasks returns an empty list; a failed query throws DataAccessException.
     */
    List<Task> findByList(long listId);

    /**
     * Insert pending task with fresh ID unique across all lists.
     * Service validates existence of list and date. Failure throws DataAccessException without mutation.
     */
    Task insert(long listId, TaskTitle title, Priority priority, Optional<DueDate> date);

    /**
     * Replace existing task without changing its ID or list membership.
     * The caller validates business rules before calling. Failure throws DataAccessException without mutation.
     */
    void replace(Task updated);

    /**
     * Remove existing task. Service verifies ownership and confirmation first.
     * Missing ID or failed deletion throws DataAccessException without mutation.
     */
    void delete(long id);
}
