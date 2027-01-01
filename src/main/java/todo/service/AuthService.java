package todo.service;

import todo.model.AppException;
import todo.model.User;
import todo.model.Username;

public final class AuthService {
    private final MemoryData data;
    private final Session session;
    private final PasswordHasher hasher;

    public AuthService(MemoryData data, Session session, PasswordHasher hasher) {
        this.data = data;
        this.session = session;
        this.hasher = hasher;
    }

    public long register(String rawUsername, String password) {
        requireGuest();
        Username username = new Username(rawUsername);
        validatePassword(password);
        if (data.users.values().stream().anyMatch(user -> user.username().equals(username))) {
            throw new AppException("نام کاربری تکراری است");
        }
        var hash = hasher.hash(password);
        User user = new User(data.nextUserId++, username, hash);
        data.users.put(user.id(), user);
        return user.id();
    }

    public void login(String rawUsername, String password) {
        requireGuest();
        if (rawUsername == null || rawUsername.isBlank() || password == null) {
            throw invalidCredentials();
        }
        Username username = new Username(rawUsername);
        User user = data.users.values().stream()
                .filter(candidate -> candidate.username().equals(username))
                .findFirst().orElseThrow(this::invalidCredentials);
        if (!hasher.matches(password, user.passwordHash())) {
            throw invalidCredentials();
        }
        session.open(user.id());
    }

    public void logout() {
        session.requireUserId();
        session.close();
    }

    public boolean authenticated() {
        return session.authenticated();
    }

    private void requireGuest() {
        if (session.authenticated()) {
            throw new AppException("ابتدا از حساب خارج شوید");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new AppException("رمز عبور الزامی است");
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new AppException("رمز عبور باید دست‌کم ۸ نویسه باشد");
        }
    }

    private AppException invalidCredentials() {
        return new AppException("نام کاربری یا رمز عبور نادرست است");
    }
}
