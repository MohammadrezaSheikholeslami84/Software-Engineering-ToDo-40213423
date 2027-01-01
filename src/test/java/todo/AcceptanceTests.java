package todo;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import todo.app.AppContext;
import todo.cli.TodoCli;
import todo.model.AppException;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.PasswordHasher;

public final class AcceptanceTests {
    private static int passed;
    private static final String PASS = "password123";
    private static final Optional<DueDate> NONE = Optional.empty();
    private static final String NOT_FOUND = "مورد یافت نشد";
    private static final String LOGIN_REQUIRED = "ابتدا وارد حساب شوید";

    private AcceptanceTests() { }

    public static void main(String[] args) {
        MutableClock clock = new MutableClock("2027-01-01T10:00:00Z");
        AppContext app = AppContext.create(clock);
        var auth = app.auth();
        var lists = app.lists();
        var tasks = app.tasks();

        reject("US01 blank username", "نام کاربری الزامی است", () -> auth.register("   ", PASS));
        reject("US01 blank password", "رمز عبور الزامی است", () -> auth.register("alice", " "));
        reject("US01 seven characters", "رمز عبور باید دست‌کم ۸ نویسه باشد", () -> auth.register("alice", "1234567"));
        check("US01 register trimmed username", auth.register("  alice  ", PASS) == 1);
        check("US01 registration leaves guest", !auth.authenticated());
        reject("US01 duplicate normalized", "نام کاربری تکراری است", () -> auth.register("alice ", PASS));
        check("US01 exact eight characters", auth.register("bob", "12345678") == 2);
        var hash = new PasswordHasher();
        var firstHash = hash.hash(PASS);
        var secondHash = hash.hash(PASS);
        check("US01 hash is salted, not plaintext", !firstHash.encoded().contains(PASS)
                && !firstHash.equals(secondHash) && hash.matches(PASS, firstHash) && !hash.matches("wrong", firstHash));
        reject("US02 unknown user", "نام کاربری یا رمز عبور نادرست است", () -> auth.login("unknown", PASS));
        reject("US02 wrong password", "نام کاربری یا رمز عبور نادرست است", () -> auth.login("alice", "bad"));
        check("US02 failures remain guest", !auth.authenticated());
        auth.login(" alice ", PASS);
        check("US02 valid credentials", auth.authenticated());

        check("US05 no lists", lists.viewLists().isEmpty());
        reject("US04 whitespace", "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد", () -> lists.createList(" "));
        reject("US04 41 code points", "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد", () -> lists.createList("a".repeat(41)));
        long work = lists.createList("  Work ");
        long home = lists.createList("Home");
        long boundary = lists.createList("a".repeat(40));
        long oneChar = lists.createList("x");
        check("US04 boundaries and trimmed names", lists.viewLists().size() == 4 && lists.viewLists().get(0).name().equals("Work"));
        reject("US04 duplicate within owner", "نام فهرست تکراری است", () -> lists.createList("Work  "));
        check("US05 empty count zero", lists.viewLists().get(0).pendingCount() == 0);
        check("US08 empty list", tasks.viewTasks(work).isEmpty());
        lists.deleteList(boundary);
        lists.deleteList(oneChar);
        check("US06 delete empty", lists.viewLists().size() == 2);
        reject("US06 nonexistent", NOT_FOUND, () -> lists.deleteList(999));

        reject("US07 blank title", "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد", () -> tasks.addTask(work, " ", Priority.LOW, NONE));
        reject("US07 81 code points", "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد", () -> tasks.addTask(work, "a".repeat(81), Priority.LOW, NONE));
        reject("US07 invalid priority", "اولویت نامعتبر است", () -> tasks.addTask(work, "Read", null, NONE));
        reject("US07 past deadline", "مهلت باید امروز یا بعد از آن باشد", () -> tasks.addTask(work, "Read", Priority.LOW, date("2026-12-31")));
        reject("US07 missing list", NOT_FOUND, () -> tasks.addTask(999, "Read", Priority.LOW, NONE));
        long a = tasks.addTask(work, "  Read ", Priority.LOW, date("2027-01-02"));
        long b = tasks.addTask(home, "Read", Priority.MEDIUM, date("2027-01-01"));
        long c = tasks.addTask(work, "Read", Priority.HIGH, date("2027-01-01"));
        long d = tasks.addTask(work, "a".repeat(80), Priority.MEDIUM, NONE);
        long e = tasks.addTask(home, "Today", Priority.HIGH, date("2027-01-03"));
        long f = tasks.addTask(home, "Later done", Priority.HIGH, date("2027-01-01"));
        long g = tasks.addTask(work, "x", Priority.LOW, NONE);
        check("US07 IDs globally unique, duplicate titles allowed", List.of(a,b,c,d,e,f,g).stream().distinct().count()==7);
        Task first = tasks.selectTask(a);
        check("US07 title trimmed, pending and all fields", first.title().value().equals("Read")
                && first.status() == TaskStatus.PENDING && first.priority()==Priority.LOW
                && first.dueDate().equals(date("2027-01-02")) && first.listId()==work);
        check("US07 title boundary and optional deadline", tasks.selectTask(d).title().value().length()==80 && tasks.selectTask(d).dueDate().isEmpty());
        check("US05 pending count", lists.viewLists().get(0).pendingCount()==4);
        reject("US06 nonempty list", "فهرست خالی نیست", () -> lists.deleteList(work));
        reject("US08 missing list", NOT_FOUND, () -> tasks.viewTasks(999));
        check("US08 list only contains own tasks", tasks.viewTasks(home).stream().map(Task::id).toList().equals(List.of(b,e,f)));
        tasks.editTask(a, "Read revised", Priority.HIGH, date("2027-01-02"));
        check("US09 edit all fields", tasks.selectTask(a).title().value().equals("Read revised") && tasks.selectTask(a).priority()==Priority.HIGH);
        tasks.editTask(d, "No deadline", Priority.LOW, date("2027-01-03"));
        tasks.editTask(d, "No deadline", Priority.LOW, NONE);
        check("US09 remove deadline", tasks.selectTask(d).dueDate().isEmpty());
        Task before = tasks.selectTask(a);
        reject("US09 invalid date atomic", "مهلت باید امروز یا بعد از آن باشد", () -> tasks.editTask(a, "Changed", Priority.MEDIUM, date("2026-12-31")));
        reject("US09 invalid priority atomic", "اولویت نامعتبر است", () -> tasks.editTask(a, "Changed", null, NONE));
        reject("US09 invalid title atomic", "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد", () -> tasks.editTask(a, " ", Priority.MEDIUM, NONE));
        check("US09 exact fields unchanged after rejected edits", sameFields(before,tasks.selectTask(a)));
        tasks.changeStatus(a,TaskStatus.DONE);
        check("US10 complete and refresh pending count", lists.viewLists().get(0).pendingCount()==3 && tasks.selectTask(a).status()==TaskStatus.DONE);
        reject("US10 duplicate done", "کار در همین وضعیت قرار دارد", () -> tasks.changeStatus(a,TaskStatus.DONE));
        reject("US09 completed edit", "کار انجام‌شده قابل ویرایش نیست", () -> tasks.editTask(a,"Changed",Priority.HIGH,NONE));
        check("US09 completed task unchanged", tasks.selectTask(a).title().value().equals("Read revised"));
        tasks.changeStatus(a,TaskStatus.PENDING);
        check("US10 reopen and refresh count", lists.viewLists().get(0).pendingCount()==4);
        reject("US10 duplicate pending", "کار در همین وضعیت قرار دارد", () -> tasks.changeStatus(a,TaskStatus.PENDING));
        reject("US10 invalid status", "وضعیت نامعتبر است", () -> tasks.changeStatus(a,null));
        tasks.changeStatus(f,TaskStatus.DONE);
        check("US12 no overdue today", tasks.viewOverdue().isEmpty());
        clock.set("2027-01-03T10:00:00Z");
        var overdue=tasks.viewOverdue();
        check("US12 earlier due date then ascending ID", overdue.stream().map(t->t.task().id()).toList().equals(List.of(b,c,a)));
        check("US12 list names", overdue.stream().map(t->t.listName()).toList().equals(List.of("Home","Work","Work")));
        check("US12 excludes today, undated and done", overdue.size()==3);
        check("US11 cancel deletion", !tasks.deleteTask(a,false) && tasks.selectTask(a).id()==a);
        auth.logout();
        check("US03 logout closes session", !auth.authenticated());
        reject("US03 guest US04", LOGIN_REQUIRED, ()->lists.createList("Guest"));
        reject("US03 guest US05", LOGIN_REQUIRED, lists::viewLists);
        reject("US03 guest US06", LOGIN_REQUIRED, ()->lists.deleteList(work));
        reject("US03 guest US07", LOGIN_REQUIRED, ()->tasks.addTask(work,"Guest",Priority.LOW,NONE));
        reject("US03 guest US08", LOGIN_REQUIRED, ()->tasks.viewTasks(work));
        reject("US03 guest US09", LOGIN_REQUIRED, ()->tasks.editTask(a,"Guest",Priority.LOW,NONE));
        reject("US03 guest US10", LOGIN_REQUIRED, ()->tasks.changeStatus(a,TaskStatus.DONE));
        reject("US03 guest US11", LOGIN_REQUIRED, ()->tasks.deleteTask(a,true));
        reject("US03 guest US12", LOGIN_REQUIRED, tasks::viewOverdue);
        auth.login("bob","12345678");
        check("US05 isolation", lists.viewLists().isEmpty());
        long bobList=lists.createList("Work");
        long bobTask=tasks.addTask(bobList,"Private",Priority.MEDIUM,NONE);
        check("US04 same list name different owner", lists.viewLists().size()==1);
        reject("US06 foreign list", NOT_FOUND, ()->lists.deleteList(work));
        reject("US07 foreign list", NOT_FOUND, ()->tasks.addTask(work,"Attack",Priority.LOW,NONE));
        reject("US08 foreign list", NOT_FOUND, ()->tasks.viewTasks(work));
        reject("US09 foreign task", NOT_FOUND, ()->tasks.editTask(a,"Attack",Priority.LOW,NONE));
        reject("US10 foreign task", NOT_FOUND, ()->tasks.changeStatus(a,TaskStatus.DONE));
        reject("US11 foreign task", NOT_FOUND, ()->tasks.deleteTask(a,true));
        reject("US09 missing task", NOT_FOUND, ()->tasks.editTask(999,"Attack",Priority.LOW,NONE));
        reject("US10 missing task", NOT_FOUND, ()->tasks.changeStatus(999,TaskStatus.DONE));
        reject("US11 missing task", NOT_FOUND, ()->tasks.deleteTask(999,true));
        check("US12 foreign overdue excluded", tasks.viewOverdue().isEmpty());
        check("US11 delete pending", tasks.deleteTask(bobTask,true) && tasks.viewTasks(bobList).isEmpty());
        auth.logout();
        auth.login("alice",PASS);
        check("US03 data retained and foreign attempts unchanged", tasks.selectTask(a).title().value().equals("Read revised") && tasks.viewTasks(work).size()==4);
        check("US11 delete completed", tasks.deleteTask(f,true));
        long justDone=lists.createList("Only done");
        long done=tasks.addTask(justDone,"Done",Priority.LOW,NONE);
        tasks.changeStatus(done,TaskStatus.DONE);
        reject("US06 completed still blocks deletion", "فهرست خالی نیست", ()->lists.deleteList(justDone));
        tasks.deleteTask(done,true);
        lists.deleteList(justDone);
        check("US06 after last task removed", lists.viewLists().stream().noneMatch(list->list.id()==justDone));
        check("US11 remove and update count", tasks.deleteTask(g,true) && lists.viewLists().get(0).pendingCount()==3);
        cliChecks(clock);
        check("Data reset only on new process/context", AppContext.create(clock).auth().authenticated()==false);
        System.out.println("TOTAL PASS: "+passed);
    }

    private static void cliChecks(Clock clock) {
        var app=AppContext.create(clock);
        String input=String.join("\n","1","demo",PASS,"2","demo","bad","2","demo",PASS,"5","4","A","5",
                "8","1","7","1","bad date","1","2027-02-30","7","1","bad priority","4",
                "7","1","valid","3","","8","1","11","1","n","8","1","10","1","2",
                "5","6","1","11","1","y","6","1","12","3","5","0","");
        StringWriter writer=new StringWriter();
        new TodoCli(app.auth(),app.lists(),app.tasks(),new Scanner(input),new PrintWriter(writer,true)).run();
        String out=writer.toString();
        check("CLI login error and success", out.contains("نام کاربری یا رمز عبور نادرست است") && out.contains("ورود موفق"));
        check("CLI empty messages and zero count", out.contains("هیچ فهرستی ندارید") && out.contains("فهرست خالی است") && out.contains("باقی‌مانده=0"));
        check("CLI invalid Gregorian date/priority", out.contains("تاریخ نامعتبر است") && out.contains("اولویت نامعتبر است"));
        check("CLI item details and cancellation", out.contains("ID=1 | valid | زیاد | بدون مهلت | انجام‌نشده") && out.contains("حذف لغو شد"));
        check("CLI completed list deletion blocked", out.contains("فهرست خالی نیست"));
        check("CLI actual deletion and logout guard", out.contains("کار حذف شد") && out.contains("فهرست حذف شد") && out.contains(LOGIN_REQUIRED));
        check("CLI empty overdue message",out.contains("کار عقب‌افتاده‌ای وجود ندارد"));
    }

    private static Optional<DueDate> date(String value) {
        return Optional.of(new DueDate(LocalDate.parse(value)));
    }

    private static boolean sameFields(Task a, Task b) {
        return a.id()==b.id() && a.listId()==b.listId() && a.title().equals(b.title())
                && a.priority()==b.priority() && a.dueDate().equals(b.dueDate()) && a.status()==b.status();
    }

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError(name);
        }
        passed++;
        System.out.println("PASS "+name);
    }

    private static void reject(String name, String message, Runnable operation) {
        try {
            operation.run();
        } catch (AppException exception) {
            check(name,exception.getMessage().equals(message));
            return;
        }
        throw new AssertionError("Expected rejection: "+name);
    }

    private static final class MutableClock extends Clock {
        private Instant instant;
        MutableClock(String value) { set(value); }
        void set(String value) { instant=Instant.parse(value); }
        @Override public Instant instant() { return instant; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(instant,zone); }
    }
}
