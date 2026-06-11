package com.example.json;

import com.example.json.token.Token;
import com.example.json.token.TokenType;

import java.util.ArrayList;
import java.util.List;

public class JsonLexer {
    private final String input;
    private int pos;

    public JsonLexer(String input) {
        this.input = input;
        this.pos = 0;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (pos < input.length()) {
            skipWhitespace();
            if (pos >= input.length()) break;

            char c = input.charAt(pos);
            int start = pos;

            switch (c) {
                case '{' -> { tokens.add(new Token(TokenType.LBRACE,    "{", start)); pos++; }
                case '}' -> { tokens.add(new Token(TokenType.RBRACE,    "}", start)); pos++; }
                case '[' -> { tokens.add(new Token(TokenType.LBRACKET,  "[", start)); pos++; }
                case ']' -> { tokens.add(new Token(TokenType.RBRACKET,  "]", start)); pos++; }
                case ':' -> { tokens.add(new Token(TokenType.COLON,     ":", start)); pos++; }
                case ',' -> { tokens.add(new Token(TokenType.COMMA,     ",", start)); pos++; }
                case '"' -> tokens.add(readString(start));
                case 't' -> tokens.add(readLiteral("true",  TokenType.TRUE,  start));
                case 'f' -> tokens.add(readLiteral("false", TokenType.FALSE, start));
                case 'n' -> tokens.add(readLiteral("null",  TokenType.NULL,  start));
                default  -> {
                    if (c == '-' || Character.isDigit(c)) {
                        tokens.add(readNumber(start));
                    } else {
                        throw new JsonParseException("Unexpected character '" + c + "'", pos);
                    }
                }
            }
        }
        tokens.add(new Token(TokenType.EOF, "", pos));
        return tokens;
    }

    private void skipWhitespace() {
        while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) pos++;
    }

    private Token readString(int start) {
        pos++; // skip opening '"'
        StringBuilder sb = new StringBuilder();
        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (c == '"') {
                pos++;
                return new Token(TokenType.STRING, sb.toString(), start);
            }
            if (c == '\\') {
                pos++;
                if (pos >= input.length()) break;
                char esc = input.charAt(pos);
                switch (esc) {
                    case '"'  -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/'  -> sb.append('/');
                    case 'b'  -> sb.append('\b');
                    case 'f'  -> sb.append('\f');
                    case 'n'  -> sb.append('\n');
                    case 'r'  -> sb.append('\r');
                    case 't'  -> sb.append('\t');
                    case 'u'  -> {
                        if (pos + 4 >= input.length())
                            throw new JsonParseException("Invalid unicode escape", pos);
                        String hex = input.substring(pos + 1, pos + 5);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                    }
                    default -> throw new JsonParseException("Invalid escape '\\" + esc + "'", pos);
                }
                pos++;
            } else {
                sb.append(c);
                pos++;
            }
        }
        throw new JsonParseException("Unterminated string", start);
    }

    private Token readNumber(int start) {
        StringBuilder sb = new StringBuilder();
        if (peek() == '-') sb.append(input.charAt(pos++));
        while (pos < input.length() && Character.isDigit(input.charAt(pos))) sb.append(input.charAt(pos++));
        if (pos < input.length() && input.charAt(pos) == '.') {
            sb.append(input.charAt(pos++));
            while (pos < input.length() && Character.isDigit(input.charAt(pos))) sb.append(input.charAt(pos++));
        }
        if (pos < input.length() && (input.charAt(pos) == 'e' || input.charAt(pos) == 'E')) {
            sb.append(input.charAt(pos++));
            if (pos < input.length() && (input.charAt(pos) == '+' || input.charAt(pos) == '-'))
                sb.append(input.charAt(pos++));
            while (pos < input.length() && Character.isDigit(input.charAt(pos))) sb.append(input.charAt(pos++));
        }
        return new Token(TokenType.NUMBER, sb.toString(), start);
    }

    private Token readLiteral(String literal, TokenType type, int start) {
        if (input.startsWith(literal, pos)) {
            pos += literal.length();
            return new Token(type, literal, start);
        }
        throw new JsonParseException("Unexpected token", pos);
    }

    private char peek() {
        return pos < input.length() ? input.charAt(pos) : '\0';
    }
}
