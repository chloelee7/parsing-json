package com.example.json;

import com.example.json.value.*;

public class Main {
    public static void main(String[] args) {
        demo1_primitives();
        demo2_nested();
        demo3_array();
        demo4_roundtrip();
        demo5_patternMatch();
        demo6_errorHandling();
    }

    // ------------------------------------------------------------------

    static void demo1_primitives() {
        section("1. Primitive Values");
        print("string",  JsonParser.parse("\"hello world\""));
        print("integer", JsonParser.parse("42"));
        print("float",   JsonParser.parse("3.14"));
        print("sci",     JsonParser.parse("1.5e3"));
        print("neg",     JsonParser.parse("-7"));
        print("true",    JsonParser.parse("true"));
        print("false",   JsonParser.parse("false"));
        print("null",    JsonParser.parse("null"));
    }

    static void demo2_nested() {
        section("2. Nested Object");
        String json = """
            {
              "user": {
                "id": 1,
                "name": "Alice",
                "active": true,
                "address": null,
                "scores": [95, 87, 100]
              }
            }
            """;
        JsonObject root = JsonParser.parse(json).asObject();
        JsonObject user = root.get("user").asObject();

        System.out.println("id     : " + user.get("id").asLong());
        System.out.println("name   : " + user.get("name").asString());
        System.out.println("active : " + user.get("active").asBoolean());
        System.out.println("addr   : " + (user.get("address").isNull() ? "(null)" : "present"));

        JsonArray scores = user.get("scores").asArray();
        for (int i = 0; i < scores.size(); i++) {
            System.out.println("score[" + i + "]: " + scores.get(i).asLong());
        }
    }

    static void demo3_array() {
        section("3. Array of Objects");
        String json = """
            [
              {"lang": "Java",   "year": 1995},
              {"lang": "Kotlin", "year": 2016},
              {"lang": "Go",     "year": 2009}
            ]
            """;
        JsonArray arr = JsonParser.parse(json).asArray();
        for (JsonValue item : arr.elements()) {
            JsonObject obj = item.asObject();
            System.out.printf("%-8s (since %d)%n",
                obj.get("lang").asString(),
                obj.get("year").asLong());
        }
    }

    static void demo4_roundtrip() {
        section("4. Serialization Roundtrip");
        String original = "{\"a\":1,\"b\":[true,false,null],\"c\":{\"d\":\"hello\"}}";
        JsonValue parsed = JsonParser.parse(original);
        String serialized = parsed.toJsonString();
        System.out.println("original  : " + original);
        System.out.println("serialized: " + serialized);
        System.out.println("match     : " + original.equals(serialized));
    }

    static void demo5_patternMatch() {
        section("5. Pattern Matching (Java 17 sealed)");
        String json = "[42, \"text\", true, null, {\"k\":1}]";
        JsonArray arr = JsonParser.parse(json).asArray();
        for (JsonValue v : arr.elements()) {
            String desc = switch (v) {
                case JsonNumber  n -> "number  → " + n.getDoubleValue();
                case JsonString  s -> "string  → " + s.getValue();
                case JsonBoolean b -> "boolean → " + b.getValue();
                case JsonNull    ignored -> "null";
                case JsonObject  o -> "object  → keys: " + o.keys();
                case JsonArray   a -> "array   → size: " + a.size();
            };
            System.out.println(desc);
        }
    }

    static void demo6_errorHandling() {
        section("6. Error Handling");
        String[] invalid = {
            "{invalid}",
            "{\"a\":}",
            "[1,2,]",
            "\"unterminated",
        };
        for (String bad : invalid) {
            try {
                JsonParser.parse(bad);
                System.out.println("FAIL (no exception): " + bad);
            } catch (JsonParseException e) {
                System.out.println("OK  [" + bad + "] → " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------

    static void section(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    static void print(String label, JsonValue v) {
        System.out.printf("%-8s : %s%n", label, v.toJsonString());
    }
}
