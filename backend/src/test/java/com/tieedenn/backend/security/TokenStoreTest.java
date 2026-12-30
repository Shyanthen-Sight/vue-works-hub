package com.tieedenn.backend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TokenStoreTest {

    private final TokenStore tokenStore = new TokenStore();

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void issueThenGet_returnsSameEntry() {
        String token = tokenStore.issue(900001L, "900001", "管理员", "admin");
        assertNotNull(token);
        assertFalse(token.contains("-"));
        TokenStore.Entry entry = tokenStore.get(token);
        assertNotNull(entry);
        assertEquals(900001L, entry.userId());
        assertEquals("900001", entry.username());
        assertEquals("管理员", entry.realName());
        assertEquals("admin", entry.role());
    }

    @Test
    void getUnknownOrNullToken_returnsNull() {
        assertNull(tokenStore.get(null));
        assertNull(tokenStore.get("not-exists"));
    }

    @Test
    void revoke_thenGetReturnsNull() {
        String token = tokenStore.issue(1L, "u", "U", "student");
        tokenStore.revoke(token);
        assertNull(tokenStore.get(token));
    }

    @Test
    void revokeNull_doesNotThrow() {
        assertDoesNotThrow(() -> tokenStore.revoke(null));
    }

    @Test
    void revokeByUserId_removesAllTokensOfThatUserOnly() {
        String t1 = tokenStore.issue(1L, "u1", "U1", "admin");
        String t2 = tokenStore.issue(1L, "u1", "U1", "admin");
        String t3 = tokenStore.issue(2L, "u2", "U2", "student");

        tokenStore.revokeByUserId(1L);

        assertNull(tokenStore.get(t1));
        assertNull(tokenStore.get(t2));
        assertNotNull(tokenStore.get(t3));
        assertDoesNotThrow(() -> tokenStore.revokeByUserId(null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void expiredEntry_returnsNullAndIsRemoved() throws Exception {
        Field field = TokenStore.class.getDeclaredField("store");
        field.setAccessible(true);
        Map<String, TokenStore.Entry> store = (Map<String, TokenStore.Entry>) field.get(tokenStore);
        store.put("expired", new TokenStore.Entry(1L, "u", "U", "student", System.currentTimeMillis() - 1000));

        assertNull(tokenStore.get("expired"));
        assertFalse(store.containsKey("expired"));
    }
}
