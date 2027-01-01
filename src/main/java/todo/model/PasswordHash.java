package todo.model;

import java.util.Objects;

/** Salt and derived key, never the clear-text password. */
public record PasswordHash(String encoded) {
    public PasswordHash {
        Objects.requireNonNull(encoded);
        if (encoded.isBlank()) {
            throw new IllegalArgumentException("Empty hash");
        }
    }

    @Override
    public String toString() {
        return "[protected hash]";
    }
}
