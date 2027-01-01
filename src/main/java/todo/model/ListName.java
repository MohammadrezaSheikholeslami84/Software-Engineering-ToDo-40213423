package todo.model;

/** Immutable normalized value; equality is value-based. */
public record ListName(String value) {
    public ListName {
        value = TextRules.normalized(value, 40, "نام فهرست باید بین ۱ تا ۴۰ نویسه باشد");
    }
}
