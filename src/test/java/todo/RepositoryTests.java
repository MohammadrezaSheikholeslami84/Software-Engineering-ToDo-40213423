package todo;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Clock;
import java.util.Optional;
import java.util.Scanner;
import todo.cli.TodoCli;
import todo.model.*;
import todo.repository.*;
import todo.repository.memory.*;
import todo.service.*;

public final class RepositoryTests {
    private static int passed;

    public static void main(String[] args) {
        UserRepository users = new InMemoryUserRepository();
        TodoListRepository lists = new InMemoryTodoListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        var name = new Username("alice");
        var hash = new PasswordHash("test-hash");
        check("User missing != failure", users.findByUsername(name).isEmpty());
        User user = users.insert(name,hash);
        check("User create then find", users.findByUsername(name).orElseThrow().equals(user));
        fails("User duplicate", () -> users.insert(name,hash));
        check("User duplicate retains account", users.findByUsername(name).orElseThrow().id()==user.id());
        check("List missing and empty results", lists.findById(999).isEmpty() && lists.findByOwner(999).isEmpty());
        TodoList list = lists.insert(user.id(),new ListName("A"));
        var snapshot = lists.findByOwner(user.id());
        TodoList second = lists.insert(user.id(),new ListName("B"));
        check("List snapshot detached and ascending", snapshot.size()==1
                && lists.findByOwner(user.id()).stream().map(TodoList::id).toList().equals(java.util.List.of(list.id(),second.id())));
        try { snapshot.clear(); throw new AssertionError("Mutable snapshot"); }
        catch (UnsupportedOperationException expected) { check("List snapshot immutable",true); }
        fails("List duplicate per owner", () -> lists.insert(user.id(),new ListName("A")));
        fails("List delete missing", () -> lists.delete(999));
        check("Task missing and empty", tasks.findById(999).isEmpty() && tasks.findByList(list.id()).isEmpty());
        Task task=tasks.insert(list.id(),new TaskTitle("One"),Priority.LOW,Optional.empty());
        Task other=tasks.insert(second.id(),new TaskTitle("Other"),Priority.HIGH,Optional.empty());
        check("Task unique ID across lists",task.id()!=other.id());
        var old=tasks.findByList(list.id());
        tasks.replace(task.changeStatus(TaskStatus.DONE));
        check("Task replace same ID, no representation exposure",old.get(0).status()==TaskStatus.PENDING
                && tasks.findById(task.id()).orElseThrow().status()==TaskStatus.DONE);
        fails("Task replace cannot move lists", () -> tasks.replace(new Task(task.id(),second.id(),task.title(),
                task.priority(),task.dueDate(),task.status())));
        check("Attempted move leaves stored task unchanged",tasks.findById(task.id()).orElseThrow().listId()==list.id());
        fails("Task replace missing", () -> tasks.replace(new Task(999,list.id(),task.title(),task.priority(),task.dueDate(),task.status())));
        tasks.delete(task.id());
        fails("Task deletion missing",()->tasks.delete(task.id()));
        check("Task deletion does not affect other list",tasks.findById(task.id()).isEmpty() && tasks.findById(other.id()).isPresent());
        lists.delete(list.id());
        check("List delete then find",lists.findById(list.id()).isEmpty() && lists.findById(second.id()).isPresent());

        // Substitute a repository that cannot complete any search. No implementation details leak.
        UserRepository unavailable = new UserRepository() {
            @Override public Optional<User> findByUsername(Username username) {
                throw new DataAccessException("simulated failure");
            }
            @Override public User insert(Username username, PasswordHash passwordHash) {
                throw new AssertionError("Must not write after a failed lookup");
            }
        };
        Session session=new Session();
        AuthService auth=new AuthService(unavailable,session,new PasswordHasher());
        fails("Search failure propagates, not invalid credentials",()->auth.login("alice","password123"));
        check("Search failure leaves guest",!auth.authenticated());
        fails("Registration failure does not insert",()->auth.register("alice","password123"));
        var writer=new StringWriter();
        new TodoCli(auth,new ListService(lists,tasks,session),new TaskService(lists,tasks,session,Clock.systemUTC()),
                new Scanner("2\nalice\npassword123\n0\n"),new PrintWriter(writer,true)).run();
        check("CLI distinct data access failure",writer.toString().contains("خطا در دسترسی به داده‌ها؛ عملیات انجام نشد")
                && !writer.toString().contains("نام کاربری یا رمز عبور نادرست است"));
        System.out.println("REPOSITORY TOTAL PASS: "+passed);
    }

    private static void check(String title,boolean result) {
        if (!result) throw new AssertionError(title);
        passed++;
        System.out.println("PASS "+title);
    }

    private static void fails(String title,Runnable call) {
        try { call.run(); }
        catch (DataAccessException expected) { check(title,true); return; }
        throw new AssertionError("Expected data-access failure: "+title);
    }
}
