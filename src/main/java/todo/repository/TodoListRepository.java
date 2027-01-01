package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.ListName;
import todo.model.TodoList;

public interface TodoListRepository {
    /** Find by ID; absent returns empty, access failure throws DataAccessException. */
    Optional<TodoList> findById(long id);

    /**
     * Return a detached, immutable snapshot of all lists with this owner, by ascending ID.
     * No matches returns an empty list; access failure throws DataAccessException.
     */
    List<TodoList> findByOwner(long ownerId);

    /**
     * Insert with unique positive ID. Owner must exist (service precondition);
     * owner/name pair must be unique. Failure throws DataAccessException and changes nothing.
     */
    TodoList insert(long ownerId, ListName name);

    /**
     * Remove an existing list. The service must verify ownership and emptiness first.
     * Missing ID or access failure throws DataAccessException; no mutation on failure.
     */
    void delete(long id);
}
