package com.example.json.value;

public final class JsonString implements JsonValue {
    private final String value;

    public JsonString(String value) { this.value = value; }

    public String getValue() { return value; }

    @Override
    public String toJsonString() {
        return "\"" + escape(value) + "\"";
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public String toString() { return toJsonString(); }
}
