package com.example.json;

import com.example.json.value.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class JsonParserTest {

    // ---- primitives -------------------------------------------------- //

    @Test
    void testString() {
        JsonValue v = JsonParser.parse("\"hello\"");
        assertTrue(v.isString());
        assertEquals("hello", v.asString());
    }

    @Test
    void testInteger() {
        assertEquals(42L,  JsonParser.parse("42").asLong());
        assertEquals(-7L,  JsonParser.parse("-7").asLong());
    }

    @Test
    void testFloat() {
        assertEquals(3.14, JsonParser.parse("3.14").asDouble(), 1e-9);
        assertEquals(150.0, JsonParser.parse("1.5e2").asDouble(), 1e-9);
    }

    @Test
    void testBooleans() {
        assertTrue(JsonParser.parse("true").asBoolean());
        assertFalse(JsonParser.parse("false").asBoolean());
    }

    @Test
    void testNull() {
        assertTrue(JsonParser.parse("null").isNull());
        assertSame(JsonNull.INSTANCE, JsonParser.parse("null"));
    }

    // ---- object ------------------------------------------------------ //

    @Test
    void testEmptyObject() {
        JsonValue v = JsonParser.parse("{}");
        assertTrue(v.isObject());
        assertTrue(v.asObject().keys().isEmpty());
    }

    @Test
    void testSimpleObject() {
        JsonObject obj = JsonParser.parse("{\"name\":\"Bob\",\"age\":25}").asObject();
        assertEquals("Bob", obj.get("name").asString());
        assertEquals(25L,   obj.get("age").asLong());
    }

    @Test
    void testObjectPreservesInsertionOrder() {
        JsonObject obj = JsonParser.parse("{\"c\":3,\"a\":1,\"b\":2}").asObject();
        assertArrayEquals(new String[]{"c", "a", "b"}, obj.keys().toArray());
    }

    @Test
    void testNestedObject() {
        String json = "{\"outer\":{\"inner\":\"value\"}}";
        JsonObject inner = JsonParser.parse(json).asObject().get("outer").asObject();
        assertEquals("value", inner.get("inner").asString());
    }

    // ---- array ------------------------------------------------------- //

    @Test
    void testEmptyArray() {
        JsonArray arr = JsonParser.parse("[]").asArray();
        assertEquals(0, arr.size());
        assertTrue(arr.isEmpty());
    }

    @Test
    void testSimpleArray() {
        JsonArray arr = JsonParser.parse("[1,2,3]").asArray();
        assertEquals(3, arr.size());
        assertEquals(1L, arr.get(0).asLong());
        assertEquals(3L, arr.get(2).asLong());
    }

    @Test
    void testMixedArray() {
        JsonArray arr = JsonParser.parse("[1,\"two\",true,null,{}]").asArray();
        assertTrue(arr.get(0).isNumber());
        assertTrue(arr.get(1).isString());
        assertTrue(arr.get(2).isBoolean());
        assertTrue(arr.get(3).isNull());
        assertTrue(arr.get(4).isObject());
    }

    @Test
    void testNestedArray() {
        JsonArray inner = JsonParser.parse("[[1,2],[3,4]]").asArray().get(1).asArray();
        assertEquals(3L, inner.get(0).asLong());
    }

    // ---- complex ----------------------------------------------------- //

    @Test
    void testDeepNesting() {
        String json = "{\"a\":{\"b\":{\"c\":[1,true,null]}}}";
        JsonArray leaf = JsonParser.parse(json)
            .asObject().get("a")
            .asObject().get("b")
            .asObject().get("c")
            .asArray();
        assertEquals(1L, leaf.get(0).asLong());
        assertTrue(leaf.get(1).asBoolean());
        assertTrue(leaf.get(2).isNull());
    }

    @Test
    void testArrayOfObjects() {
        String json = "[{\"id\":1},{\"id\":2}]";
        JsonArray arr = JsonParser.parse(json).asArray();
        assertEquals(1L, arr.get(0).asObject().get("id").asLong());
        assertEquals(2L, arr.get(1).asObject().get("id").asLong());
    }

    // ---- serialization ----------------------------------------------- //

    @Test
    void testRoundtripObject() {
        String input = "{\"x\":1,\"y\":[2,3],\"z\":null}";
        assertEquals(input, JsonParser.parse(input).toJsonString());
    }

    @Test
    void testRoundtripArray() {
        String input = "[1,\"two\",false,null]";
        assertEquals(input, JsonParser.parse(input).toJsonString());
    }

    @Test
    void testStringEscapeRoundtrip() {
        JsonValue v = JsonParser.parse("\"hello\\nworld\"");
        assertEquals("hello\nworld", v.asString());
        assertEquals("\"hello\\nworld\"", v.toJsonString());
    }

    // ---- number edge cases ------------------------------------------- //

    @Test
    void testNumberIsInteger() {
        assertTrue(((JsonNumber) JsonParser.parse("42")).isInteger());
        assertFalse(((JsonNumber) JsonParser.parse("3.14")).isInteger());
    }

    @Test
    void testBigNumber() {
        long big = Long.MAX_VALUE;
        assertEquals(big, JsonParser.parse(String.valueOf(big)).asLong());
    }

    // ---- scale -------------------------------------------------------- //

    @Test
    void testLargeArray() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 1000; i++) {
            if (i > 0) sb.append(",");
            sb.append(i);
        }
        sb.append("]");
        JsonArray arr = JsonParser.parse(sb.toString()).asArray();
        assertEquals(1000, arr.size());
        assertEquals(999L, arr.get(999).asLong());
    }

    // ---- error cases ------------------------------------------------- //

    @ParameterizedTest
    @ValueSource(strings = {
        "{invalid}",
        "{\"a\":}",
        "[1,2,]",
        "{\"a\":1,}",
        "{\"a\"}",
        "",
        "   ",
    })
    void testInvalidJsonThrows(String bad) {
        assertThrows(JsonParseException.class, () -> JsonParser.parse(bad));
    }

    @Test
    void testTrailingDataThrows() {
        assertThrows(JsonParseException.class, () -> JsonParser.parse("{} extra"));
    }

    // ---- sealed pattern match ---------------------------------------- //

    @Test
    void testSealedSwitchCoverage() {
        String json = "[1, \"s\", true, false, null, {}, []]";
        JsonArray arr = JsonParser.parse(json).asArray();
        for (JsonValue v : arr.elements()) {
            // 컴파일러가 sealed hierarchy 완전 검사 → default 불필요
            String type = switch (v) {
                case JsonNumber  ignored -> "number";
                case JsonString  ignored -> "string";
                case JsonBoolean ignored -> "boolean";
                case JsonNull    ignored -> "null";
                case JsonObject  ignored -> "object";
                case JsonArray   ignored -> "array";
            };
            assertNotNull(type);
        }
    }
}
