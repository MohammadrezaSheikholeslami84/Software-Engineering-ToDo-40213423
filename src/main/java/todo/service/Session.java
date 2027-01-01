package todo.service;

import java.util.OptionalLong;
import todo.model.AppException;

/** Holds only the ID of the authenticated user. */
public final class Session {
    private Long userId;

    public boolean authenticated() {
        return userId != null;
    }

    public OptionalLong currentUserId() {
        return userId == null ? OptionalLong.empty() : OptionalLong.of(userId);
    }

    public long requireUserId() {
        return currentUserId().orElseThrow(() -> new AppException("ابتدا وارد حساب شوید"));
    }

    void open(long id) {
        userId = id;
    }

    void close() {
        userId = null;
    }
}
