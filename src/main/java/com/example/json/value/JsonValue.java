package com.example.json.value;

/**
 * Sealed hierarchy: JSON 값 타입을 컴파일 타임에 완전히 열거.
 * switch expression의 exhaustiveness 검사를 활용할 수 있음.
 */
public sealed interface JsonValue
        permits JsonObject, JsonArray, JsonString, JsonNumber, JsonBoolean, JsonNull {

    String toJsonString();

    default boolean isObject()  { return this instanceof JsonObject; }
    default boolean isArray()   { return this instanceof JsonArray; }
    default boolean isString()  { return this instanceof JsonString; }
    default boolean isNumber()  { return this instanceof JsonNumber; }
    default boolean isBoolean() { return this instanceof JsonBoolean; }
    default boolean isNull()    { return this instanceof JsonNull; }

    default JsonObject  asObject()  { return (JsonObject)  this; }
    default JsonArray   asArray()   { return (JsonArray)   this; }
    default String      asString()  { return ((JsonString)  this).getValue(); }
    default double      asDouble()  { return ((JsonNumber)  this).getDoubleValue(); }
    default long        asLong()    { return ((JsonNumber)  this).getLongValue(); }
    default boolean     asBoolean() { return ((JsonBoolean) this).getValue(); }
}
