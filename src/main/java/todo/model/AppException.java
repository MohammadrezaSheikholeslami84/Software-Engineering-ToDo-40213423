package todo.model;

/** A rejected domain/application operation; its message is safe for the CLI. */
public final class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }
}
