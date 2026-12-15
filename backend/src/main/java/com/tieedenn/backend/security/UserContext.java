package com.tieedenn.backend.security;

public final class UserContext {

    private static final ThreadLocal<TokenStore.Entry> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(TokenStore.Entry entry) {
        HOLDER.set(entry);
    }

    public static TokenStore.Entry get() {
        return HOLDER.get();
    }

    public static Long userId() {
        TokenStore.Entry entry = HOLDER.get();
        return entry == null ? null : entry.userId();
    }

    public static String role() {
        TokenStore.Entry entry = HOLDER.get();
        return entry == null ? null : entry.role();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
