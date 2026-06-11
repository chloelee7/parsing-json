package com.example.json;

import com.example.json.token.Token;
import com.example.json.token.TokenType;
import com.example.json.value.*;

import java.util.List;

public class JsonParser {
    private final List<Token> tokens;
    private int pos;

    private JsonParser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
    }

    public static JsonValue parse(String input) {
        if (input == null || input.isBlank())
            throw new JsonParseException("Empty input");

        List<Token> tokens = new JsonLexer(input).tokenize();
        JsonParser parser = new JsonParser(tokens);
        JsonValue result = parser.parseValue();

        if (parser.peek().getType() != TokenType.EOF)
            throw new JsonParseException("Unexpected token after JSON value: " + parser.peek());

        return result;
    }

    // ------------------------------------------------------------------ //

    private JsonValue parseValue() {
        Token token = peek();
        return switch (token.getType()) {
            case LBRACE   -> parseObject();
            case LBRACKET -> parseArray();
            case STRING   -> { consume(); yield new JsonString(token.getValue()); }
            case NUMBER   -> { consume(); yield new JsonNumber(token.getValue()); }
            case TRUE     -> { consume(); yield JsonBoolean.TRUE; }
            case FALSE    -> { consume(); yield JsonBoolean.FALSE; }
            case NULL     -> { consume(); yield JsonNull.INSTANCE; }
            default -> throw new JsonParseException("Unexpected token: " + token, token.getPosition());
        };
    }

    private JsonObject parseObject() {
        expect(TokenType.LBRACE);
        JsonObject obj = new JsonObject();

        if (peek().getType() == TokenType.RBRACE) { consume(); return obj; }

        do {
            Token keyToken = expect(TokenType.STRING);
            expect(TokenType.COLON);
            obj.put(keyToken.getValue(), parseValue());
        } while (consumeIf(TokenType.COMMA));

        expect(TokenType.RBRACE);
        return obj;
    }

    private JsonArray parseArray() {
        expect(TokenType.LBRACKET);
        JsonArray arr = new JsonArray();

        if (peek().getType() == TokenType.RBRACKET) { consume(); return arr; }

        do {
            arr.add(parseValue());
        } while (consumeIf(TokenType.COMMA));

        expect(TokenType.RBRACKET);
        return arr;
    }

    // ------------------------------------------------------------------ //

    private Token peek() { return tokens.get(pos); }

    private Token consume() { return tokens.get(pos++); }

    private Token expect(TokenType type) {
        Token t = peek();
        if (t.getType() != type)
            throw new JsonParseException(
                "Expected " + type + " but got " + t.getType(), t.getPosition());
        return consume();
    }

    private boolean consumeIf(TokenType type) {
        if (peek().getType() == type) { consume(); return true; }
        return false;
    }
}
