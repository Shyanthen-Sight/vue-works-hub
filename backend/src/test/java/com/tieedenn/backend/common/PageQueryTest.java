package com.tieedenn.backend.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PageQueryTest {

    @Test
    void defaults_arePageOneSizeTen() {
        PageQuery q = new PageQuery();
        assertEquals(1, q.safePageNum());
        assertEquals(10, q.safePageSize());
        assertEquals(0, q.offset());
    }

    @Test
    void invalidValues_fallBackToDefaults() {
        PageQuery q = new PageQuery();
        q.setPageNum(-3);
        q.setPageSize(0);
        assertEquals(1, q.safePageNum());
        assertEquals(10, q.safePageSize());
    }

    @Test
    void pageSizeIsCappedAt100() {
        PageQuery q = new PageQuery();
        q.setPageNum(3);
        q.setPageSize(500);
        assertEquals(3, q.safePageNum());
        assertEquals(100, q.safePageSize());
        assertEquals(200, q.offset());
    }
}
