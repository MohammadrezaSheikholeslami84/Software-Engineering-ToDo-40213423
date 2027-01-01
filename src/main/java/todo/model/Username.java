package todo.model;

/** Immutable normalized value; equality is value-based. */
public record Username(String value) {
    public Username {
        value = TextRules.normalized(value, Integer.MAX_VALUE, "نام کاربری الزامی است");
    }
}
