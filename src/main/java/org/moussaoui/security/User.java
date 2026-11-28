package org.moussaoui.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class User {

    private final String username;
    private final String passwordHash;
    private final Set<String> roles;

    public User(String username, String passwordHash, String... roles) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.roles = new HashSet<>(Arrays.asList(roles));
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<String> getRoles() {
        return Collections.unmodifiableSet(roles);
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    @Override
    public String toString() {
        return username + " " + roles;
    }
}
