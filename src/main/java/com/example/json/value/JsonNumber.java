package com.example.json.value;

import java.math.BigDecimal;

public final class JsonNumber implements JsonValue {
    private final BigDecimal value;

    public JsonNumber(String raw) {
        this.value = new BigDecimal(raw);
    }

    public double     getDoubleValue()      { return value.doubleValue(); }
    public long       getLongValue()        { return value.longValueExact(); }
    public int        getIntValue()         { return value.intValueExact(); }
    public BigDecimal getBigDecimalValue()  { return value; }

    public boolean isInteger() {
        try { value.longValueExact(); return true; }
        catch (ArithmeticException e) { return false; }
    }

    @Override
    public String toJsonString() {
        return value.stripTrailingZeros().toPlainString();
    }

    @Override
    public String toString() { return toJsonString(); }
}
