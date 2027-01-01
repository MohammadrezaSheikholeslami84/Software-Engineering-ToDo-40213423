package todo.model;

import java.util.Objects;

/** A list belongs to exactly one user for its entire life. */
public record TodoList(long id, long ownerId, ListName name) {
    public TodoList {
        if (id <= 0 || ownerId <= 0) {
            throw new IllegalArgumentException("Invalid list or owner ID");
        }
        Objects.requireNonNull(name);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TodoList list && id == list.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
