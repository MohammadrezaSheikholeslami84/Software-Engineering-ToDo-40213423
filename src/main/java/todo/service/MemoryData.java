package todo.service;

import java.util.LinkedHashMap;
import java.util.Map;
import todo.model.Task;
import todo.model.TodoList;
import todo.model.User;

/** Initial version: shared in-memory representation directly accessed by services. */
public final class MemoryData {
    final Map<Long, User> users = new LinkedHashMap<>();
    final Map<Long, TodoList> lists = new LinkedHashMap<>();
    final Map<Long, Task> tasks = new LinkedHashMap<>();
    long nextUserId = 1;
    long nextListId = 1;
    long nextTaskId = 1;
}
