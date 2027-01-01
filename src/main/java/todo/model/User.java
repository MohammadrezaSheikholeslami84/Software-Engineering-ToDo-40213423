package todo.model;

import java.util.Objects;

/** Identity is the immutable user ID; credentials are never stored in clear text. */
public record User(long id, Username username, PasswordHash passwordHash) {
    public User {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        Objects.requireNonNull(username);
        Objects.requireNonNull(passwordHash);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof User user && id == user.id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
