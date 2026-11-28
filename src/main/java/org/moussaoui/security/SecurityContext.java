package org.moussaoui.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

/**
 * Amélioration - pattern SINGLETON : contexte de sécurité unique de
 * l'application (utilisateurs, authentification, utilisateur courant).
 * Les mots de passe sont stockés sous forme de hash SHA-256.
 */
public final class SecurityContext {

    private static volatile SecurityContext instance;

    private final Map<String, User> users = new HashMap<>();
    private User currentUser;

    private SecurityContext() {
        addUser("admin", "admin123", "ADMIN", "USER");
        addUser("user", "user123", "USER");
    }

    public static SecurityContext getInstance() {
        if (instance == null) {
            synchronized (SecurityContext.class) {
                if (instance == null) {
                    instance = new SecurityContext();
                }
            }
        }
        return instance;
    }

    public void addUser(String username, String password, String... roles) {
        users.put(username, new User(username, hash(password), roles));
    }

    public User login(String username, String password) {
        User u = users.get(username);
        if (u == null || !u.getPasswordHash().equals(hash(password))) {
            currentUser = null;
            throw new AuthenticationException("Identifiants invalides pour '" + username + "'");
        }
        currentUser = u;
        return u;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    static String hash(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
