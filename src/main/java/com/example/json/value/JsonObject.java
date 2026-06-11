package com.example.json.value;

import java.util.*;

public final class JsonObject implements JsonValue {
    private final Map<String, JsonValue> fields;

    public JsonObject() { this.fields = new LinkedHashMap<>(); }

    public void put(String key, JsonValue value)        { fields.put(key, value); }
    public JsonValue get(String key)                    { return fields.get(key); }
    public boolean has(String key)                      { return fields.containsKey(key); }
    public Optional<JsonValue> getOptional(String key)  { return Optional.ofNullable(fields.get(key)); }
    public Set<String> keys()                           { return Collections.unmodifiableSet(fields.keySet()); }
    public Map<String, JsonValue> entries()             { return Collections.unmodifiableMap(fields); }

    @Override
    public String toJsonString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, JsonValue> entry : fields.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(escapeKey(entry.getKey())).append("\":");
            sb.append(entry.getValue().toJsonString());
            first = false;
        }
        return sb.append("}").toString();
    }

    private String escapeKey(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    @Override
    public String toString() { return toJsonString(); }
}
