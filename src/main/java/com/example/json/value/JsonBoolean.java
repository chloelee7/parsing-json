package com.example.json.value;

public final class JsonBoolean implements JsonValue {
    public static final JsonBoolean TRUE  = new JsonBoolean(true);
    public static final JsonBoolean FALSE = new JsonBoolean(false);

    private final boolean value;

    private JsonBoolean(boolean value) { this.value = value; }

    public static JsonBoolean of(boolean value) { return value ? TRUE : FALSE; }

    public boolean getValue() { return value; }

    @Override
    public String toJsonString() { return value ? "true" : "false"; }

    @Override
    public String toString() { return toJsonString(); }
}
