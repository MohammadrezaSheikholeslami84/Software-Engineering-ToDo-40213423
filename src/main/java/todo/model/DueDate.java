package todo.model;

import java.time.LocalDate;
import java.util.Objects;

/** A Gregorian deadline. A previously valid deadline may become overdue. */
public record DueDate(LocalDate value) {
    public DueDate {
        Objects.requireNonNull(value);
    }

    public void validate(LocalDate today) {
        if (value.isBefore(today)) {
            throw new AppException("مهلت باید امروز یا بعد از آن باشد");
        }
    }
}
