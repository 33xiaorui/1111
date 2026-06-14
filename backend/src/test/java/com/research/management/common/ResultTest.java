package com.research.management.common;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void testSuccessWithData() {
        Result<String> result = Result.success("hello");
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertEquals("hello", result.getData());
    }

    @Test
    void testSuccessWithoutData() {
        Result<String> result = Result.success();
        assertEquals(200, result.getCode());
        assertEquals("success", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testErrorWithMessage() {
        Result<String> result = Result.error("something went wrong");
        assertEquals(500, result.getCode());
        assertEquals("something went wrong", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void testErrorWithCodeAndMessage() {
        Result<String> result = Result.error(401, "unauthorized");
        assertEquals(401, result.getCode());
        assertEquals("unauthorized", result.getMessage());
        assertNull(result.getData());
    }
}
