package todo.app;

import java.time.Clock;
import todo.service.AuthService;
import todo.service.ListService;
import todo.service.MemoryData;
import todo.service.PasswordHasher;
import todo.service.Session;
import todo.service.TaskService;

/** Composition root creates one shared store and session for a single process. */
public record AppContext(AuthService auth, ListService lists, TaskService tasks) {
    public static AppContext create(Clock clock) {
        MemoryData data = new MemoryData();
        Session session = new Session();
        return new AppContext(new AuthService(data, session, new PasswordHasher()),
                new ListService(data, session), new TaskService(data, session, clock));
    }
}
