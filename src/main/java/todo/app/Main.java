package todo.app;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Scanner;
import todo.cli.TodoCli;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        AppContext context = AppContext.create(Clock.systemDefaultZone());
        Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
        PrintWriter output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        new TodoCli(context.auth(), context.lists(), context.tasks(), input, output).run();
    }
}
