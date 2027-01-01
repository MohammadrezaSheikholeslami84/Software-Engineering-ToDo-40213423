package todo.model;

/** Immutable normalized value; equality is value-based. */
public record TaskTitle(String value) {
    public TaskTitle {
        value = TextRules.normalized(value, 80, "عنوان کار باید بین ۱ تا ۸۰ نویسه باشد");
    }
}
