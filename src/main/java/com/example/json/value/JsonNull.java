package com.example.json.value;

public final class JsonNull implements JsonValue {
    public static final JsonNull INSTANCE = new JsonNull();

    private JsonNull() {}

    @Override
    public String toJsonString() { return "null"; }

    @Override
    public String toString() { return "null"; }
}
