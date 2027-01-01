package todo.app;

import java.time.Clock;
import todo.service.AuthService;
import todo.service.ListService;
import todo.repository.memory.InMemoryUserRepository;
import todo.repository.memory.InMemoryTodoListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.service.PasswordHasher;
import todo.service.Session;
import todo.service.TaskService;

/** Composition root creates repository implementations and one shared session for a single process. */
public record AppContext(AuthService auth, ListService lists, TaskService tasks) {
    public static AppContext create(Clock clock) {
        var users = new InMemoryUserRepository();
        var lists = new InMemoryTodoListRepository();
        var tasks = new InMemoryTaskRepository();
        Session session = new Session();
        return new AppContext(new AuthService(users, session, new PasswordHasher()),
                new ListService(lists, tasks, session), new TaskService(lists, tasks, session, clock));
    }
}
