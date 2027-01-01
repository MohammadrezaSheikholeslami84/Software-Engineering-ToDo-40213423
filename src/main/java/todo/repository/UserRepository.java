package todo.repository;

import java.util.Optional;
import todo.model.PasswordHash;
import todo.model.User;
import todo.model.Username;

/** Account persistence contract. All access failures throw DataAccessException. */
public interface UserRepository {
    /**
     * Find the account with the normalized username.
     * @return the account or Optional.empty() after a successful search with no match
     * @throws DataAccessException if the search cannot be completed
     */
    Optional<User> findByUsername(Username username);

    /**
     * Insert a new account with a fresh positive ID; username and hash must be nonnull.
     * The username must not already exist. On failure storage remains unchanged.
     * @return the stored immutable account
     * @throws DataAccessException if insertion fails or username already exists
     */
    User insert(Username username, PasswordHash hash);
}
