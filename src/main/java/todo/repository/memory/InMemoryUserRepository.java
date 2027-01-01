package todo.repository.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import todo.model.PasswordHash;
import todo.model.User;
import todo.model.Username;
import todo.repository.DataAccessException;
import todo.repository.UserRepository;

/** Single-process implementation; callers only receive immutable objects. */
public final class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Optional<User> findByUsername(Username username) {
        Objects.requireNonNull(username);
        return users.values().stream().filter(user -> user.username().equals(username)).findFirst();
    }

    @Override
    public User insert(Username username, PasswordHash hash) {
        if (findByUsername(username).isPresent()) {
            throw new DataAccessException("Duplicate username");
        }
        User user = new User(nextId, username, hash);
        users.put(user.id(), user);
        nextId++;
        return user;
    }
}
