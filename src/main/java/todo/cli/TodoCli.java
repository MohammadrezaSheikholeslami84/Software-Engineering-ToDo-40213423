package todo.cli;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;
import todo.model.AppException;
import todo.model.DueDate;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.repository.DataAccessException;
import todo.service.AuthService;
import todo.service.ListService;
import todo.service.TaskService;

/** Presentation only: prompt, parse, call use cases, display results. */
public final class TodoCli {
    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    private final Scanner input;
    private final PrintWriter output;

    public TodoCli(AuthService auth, ListService lists, TaskService tasks,
                   Scanner input, PrintWriter output) {
        this.auth = auth;
        this.lists = lists;
        this.tasks = tasks;
        this.input = input;
        this.output = output;
    }

    public void run() {
        output.println("ToDo | مدیریت کارهای روزانه");
        while (true) {
            showMenu();
            if (!input.hasNextLine()) {
                break;
            }
            String command = input.nextLine().strip();
            if (command.equals("0")) {
                break;
            }
            try {
                execute(command);
            } catch (AppException exception) {
                output.println(exception.getMessage());
            } catch (DataAccessException exception) {
                output.println("خطا در دسترسی به داده‌ها؛ عملیات انجام نشد");
            } catch (EndOfInput exception) {
                break;
            }
        }
        output.println("پایان برنامه");
        output.flush();
    }

    private void showMenu() {
        if (auth.authenticated()) {
            output.println("3 خروج | 4 ایجاد فهرست | 5 فهرست‌ها | 6 حذف فهرست");
            output.println("7 افزودن کار | 8 کارها | 9 ویرایش | 10 وضعیت | 11 حذف | 12 عقب‌افتاده‌ها | 0 پایان");
        } else {
            output.println("1 ثبت‌نام | 2 ورود | 0 پایان");
        }
        output.print("> ");
        output.flush();
    }

    private void execute(String command) {
        if (List.of("3", "4", "5", "6", "7", "8", "9", "10", "11", "12").contains(command)
                && !auth.authenticated()) {
            throw new AppException("ابتدا وارد حساب شوید");
        }
        switch (command) {
            case "1" -> output.println("ثبت‌نام موفق؛ شناسه: "
                    + auth.register(read("نام کاربری"), read("رمز عبور")));
            case "2" -> {
                auth.login(read("نام کاربری"), read("رمز عبور"));
                output.println("ورود موفق");
            }
            case "3" -> {
                auth.logout();
                output.println("خروج موفق");
            }
            case "4" -> output.println("فهرست ایجاد شد؛ شناسه: " + lists.createList(read("نام فهرست")));
            case "5" -> showLists();
            case "6" -> {
                lists.deleteList(readId("شناسه فهرست"));
                output.println("فهرست حذف شد");
            }
            case "7" -> addTask();
            case "8" -> showTasks(tasks.viewTasks(readId("شناسه فهرست")));
            case "9" -> editTask();
            case "10" -> {
                long id = readId("شناسه کار");
                tasks.selectTask(id);
                tasks.changeStatus(id, readStatus());
                output.println("وضعیت تغییر کرد");
            }
            case "11" -> deleteTask();
            case "12" -> showOverdue();
            default -> output.println("گزینه نامعتبر است");
        }
    }

    private void showLists() {
        var result = lists.viewLists();
        if (result.isEmpty()) {
            output.println("هیچ فهرستی ندارید");
        }
        result.forEach(list -> output.printf("ID=%d | %s | باقی‌مانده=%d%n",
                list.id(), list.name(), list.pendingCount()));
    }

    private void addTask() {
        long id = readId("شناسه فهرست");
        tasks.verifyListAccess(id);
        String title = read("عنوان");
        Priority priority = readPriority();
        Optional<DueDate> deadline = readDate();
        output.println("کار ایجاد شد؛ شناسه: " + tasks.addTask(id, title, priority, deadline));
    }

    private void editTask() {
        long id = readId("شناسه کار");
        tasks.selectEditableTask(id);
        String title = read("عنوان جدید (برای حفظ عنوان، مقدار قبلی را وارد کنید)");
        Priority priority = readPriority();
        Optional<DueDate> deadline = readDate();
        tasks.editTask(id, title, priority, deadline);
        output.println("کار ویرایش شد");
    }

    private void deleteTask() {
        long id = readId("شناسه کار");
        tasks.selectTask(id);
        String answer = read("تأیید حذف؟ (y/n)").strip().toLowerCase(Locale.ROOT);
        if (!answer.equals("y") && !answer.equals("n")) {
            throw new AppException("پاسخ تأیید نامعتبر است");
        }
        output.println(tasks.deleteTask(id, answer.equals("y")) ? "کار حذف شد" : "حذف لغو شد");
    }

    private void showTasks(List<Task> result) {
        if (result.isEmpty()) {
            output.println("فهرست خالی است");
        }
        result.forEach(task -> output.println(formatTask(task)));
    }

    private void showOverdue() {
        var result = tasks.viewOverdue();
        if (result.isEmpty()) {
            output.println("کار عقب‌افتاده‌ای وجود ندارد");
        }
        result.forEach(item -> output.println(formatTask(item.task()) + " | فهرست=" + item.listName()));
    }

    private String formatTask(Task task) {
        String priority = switch (task.priority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        String status = task.status() == TaskStatus.DONE ? "انجام‌شده" : "انجام‌نشده";
        return "ID=" + task.id() + " | " + task.title().value() + " | " + priority
                + " | " + task.dueDate().map(date -> date.value().toString()).orElse("بدون مهلت")
                + " | " + status;
    }

    private String read(String prompt) {
        output.print(prompt + ": ");
        output.flush();
        if (!input.hasNextLine()) {
            throw new EndOfInput();
        }
        return input.nextLine();
    }

    private long readId(String prompt) {
        try {
            return Long.parseLong(read(prompt).strip());
        } catch (NumberFormatException exception) {
            throw new AppException("شناسه نامعتبر است");
        }
    }

    private Priority readPriority() {
        return switch (read("اولویت (1=کم، 2=متوسط، 3=زیاد)").strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new AppException("اولویت نامعتبر است");
        };
    }

    private TaskStatus readStatus() {
        return switch (read("وضعیت (1=انجام‌نشده، 2=انجام‌شده)").strip()) {
            case "1" -> TaskStatus.PENDING;
            case "2" -> TaskStatus.DONE;
            default -> throw new AppException("وضعیت نامعتبر است");
        };
    }

    private Optional<DueDate> readDate() {
        String raw = read("مهلت میلادی YYYY-MM-DD (خالی=بدون مهلت)").strip();
        if (raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            if (!raw.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                throw new DateTimeParseException("Invalid format", raw, 0);
            }
            return Optional.of(new DueDate(LocalDate.parse(raw)));
        } catch (DateTimeParseException exception) {
            throw new AppException("تاریخ نامعتبر است");
        }
    }

    private static final class EndOfInput extends RuntimeException { }
}
