package com.example.dacs.util;

public final class UserContext {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private UserContext() {}

    public static void setCurrentUser(String user) {
        CURRENT.set(user);
    }

    public static String getCurrentUser() {
        String u = CURRENT.get();
        return u == null ? null : u;
    }

    public static void clear() {
        CURRENT.remove();
    }
}
