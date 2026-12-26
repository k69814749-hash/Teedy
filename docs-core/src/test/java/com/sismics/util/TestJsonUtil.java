package com.sismics.util;

import jakarta.json.JsonValue;
import org.junit.Assert;
import org.junit.Test;

/**
 * Tests of {@link JsonUtil}.
 */
public class TestJsonUtil {
    @Test
    public void testNullableString() {
        Assert.assertSame(JsonValue.NULL, JsonUtil.nullable((String) null));
        Assert.assertEquals("\"hello\"", JsonUtil.nullable("hello").toString());
        Assert.assertEquals("\"\"", JsonUtil.nullable("").toString());
    }

    @Test
    public void testNullableInteger() {
        Assert.assertSame(JsonValue.NULL, JsonUtil.nullable((Integer) null));
        Assert.assertEquals("42", JsonUtil.nullable(Integer.valueOf(42)).toString());
        Assert.assertEquals("0", JsonUtil.nullable(Integer.valueOf(0)).toString());
    }

    @Test
    public void testNullableLong() {
        Assert.assertSame(JsonValue.NULL, JsonUtil.nullable((Long) null));
        Assert.assertEquals("1234567890123", JsonUtil.nullable(Long.valueOf(1234567890123L)).toString());
        Assert.assertEquals("-1", JsonUtil.nullable(Long.valueOf(-1L)).toString());
    }
}
