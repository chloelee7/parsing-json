package com.example.json;

import com.example.json.token.Token;
import com.example.json.token.TokenType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonLexerTest {

    private List<Token> lex(String input) {
        return new JsonLexer(input).tokenize();
    }

    @Test
    void testStructuralChars() {
        List<Token> tokens = lex("{}[]:,");
        assertEquals(TokenType.LBRACE,   tokens.get(0).getType());
        assertEquals(TokenType.RBRACE,   tokens.get(1).getType());
        assertEquals(TokenType.LBRACKET, tokens.get(2).getType());
        assertEquals(TokenType.RBRACKET, tokens.get(3).getType());
        assertEquals(TokenType.COLON,    tokens.get(4).getType());
        assertEquals(TokenType.COMMA,    tokens.get(5).getType());
        assertEquals(TokenType.EOF,      tokens.get(6).getType());
    }

    @Test
    void testString() {
        List<Token> tokens = lex("\"hello\"");
        assertEquals(TokenType.STRING, tokens.get(0).getType());
        assertEquals("hello", tokens.get(0).getValue());
    }

    @Test
    void testStringEscapes() {
        assertEquals("he\nllo", lex("\"he\\nllo\"").get(0).getValue());
        assertEquals("he\tllo", lex("\"he\\tllo\"").get(0).getValue());
        assertEquals("he\"llo", lex("\"he\\\"llo\"").get(0).getValue());
    }

    @Test
    void testUnicodeEscape() {
        assertEquals("A", lex("\"\\u0041\"").get(0).getValue());
        assertEquals("한", lex("\"\\uD55C\"").get(0).getValue());
    }

    @Test
    void testNumbers() {
        assertEquals("42",    lex("42").get(0).getValue());
        assertEquals("-7",    lex("-7").get(0).getValue());
        assertEquals("3.14",  lex("3.14").get(0).getValue());
        assertEquals("1.5e3", lex("1.5e3").get(0).getValue());
        assertEquals("2E-4",  lex("2E-4").get(0).getValue());
    }

    @Test
    void testLiterals() {
        assertEquals(TokenType.TRUE,  lex("true").get(0).getType());
        assertEquals(TokenType.FALSE, lex("false").get(0).getType());
        assertEquals(TokenType.NULL,  lex("null").get(0).getType());
    }

    @Test
    void testWhitespaceSkipped() {
        List<Token> tokens = lex("  {  }  ");
        assertEquals(TokenType.LBRACE, tokens.get(0).getType());
        assertEquals(TokenType.RBRACE, tokens.get(1).getType());
        assertEquals(TokenType.EOF,    tokens.get(2).getType());
    }

    @Test
    void testUnterminatedString() {
        assertThrows(JsonParseException.class, () -> lex("\"unterminated"));
    }

    @Test
    void testInvalidEscape() {
        assertThrows(JsonParseException.class, () -> lex("\"\\z\""));
    }

    @Test
    void testUnexpectedChar() {
        assertThrows(JsonParseException.class, () -> lex("@"));
    }
}
