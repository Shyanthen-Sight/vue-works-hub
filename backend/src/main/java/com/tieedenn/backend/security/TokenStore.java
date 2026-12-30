package com.tieedenn.backend.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private static final long TTL_MILLIS=24*60*60*1000L;
    private final Map<String, Entry> store=new ConcurrentHashMap<>();

    public record  Entry(Long userId, String username, String realName, String role, long expireAt){
    }
    public String issue(Long userId,String username,String realName,String role){
        String token=UUID.randomUUID().toString().replace("-","");
        store.put(token,new Entry(userId, username, realName, role,System.currentTimeMillis()+TTL_MILLIS));
        return token;
    }

    public Entry get(String token) {
        if (token == null) {
            return null;
        }
        Entry entry = store.get(token);
        if (entry == null) {
            return null;
        }
        if (entry.expireAt() < System.currentTimeMillis()) {
            store.remove(token);
            return null;
        }
        return entry;
    }

    public void revoke(String token) {
        if (token != null) {
            store.remove(token);
        }
    }

    public void revokeByUserId(Long userId) {
        if (userId == null) {
            return;
        }
        store.entrySet().removeIf(e -> userId.equals(e.getValue().userId()));
    }
}
