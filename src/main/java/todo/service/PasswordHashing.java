package todo.service;

import todo.model.PasswordHash;

/** Password hashing strategy: a salted hash and verification of its own format. */
public interface PasswordHashing {
    PasswordHash hash(String password);
    boolean matches(String password, PasswordHash hash);
}
