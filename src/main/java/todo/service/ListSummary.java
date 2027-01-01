package todo.service;

/** Read-only presentation result, with no mutable storage representation. */
public record ListSummary(long id, String name, long pendingCount) { }
