package com.example.json.value;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class JsonArray implements JsonValue {
    private final List<JsonValue> elements;

    public JsonArray() { this.elements = new ArrayList<>(); }

    public void add(JsonValue value)      { elements.add(value); }
    public JsonValue get(int index)       { return elements.get(index); }
    public int size()                     { return elements.size(); }
    public boolean isEmpty()              { return elements.isEmpty(); }
    public List<JsonValue> elements()     { return Collections.unmodifiableList(elements); }

    @Override
    public String toJsonString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < elements.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(elements.get(i).toJsonString());
        }
        return sb.append("]").toString();
    }

    @Override
    public String toString() { return toJsonString(); }
}
