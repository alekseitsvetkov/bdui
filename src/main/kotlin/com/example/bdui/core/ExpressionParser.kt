package com.example.bdui.core

private enum class TokenType {
    IDENT, STRING, NUMBER, TRUE, FALSE,
    AND, OR, EQEQ, BANGEQ, BANG,
    PLUS,
    LPAREN, RPAREN,
    EOF
}

private data class Token(val type: TokenType, val text: String)

private class Lexer(private val input: String) {
    private var pos: Int = 0
    private val length = input.length

    fun nextToken(): Token {
        skipWhitespace()
        if (pos >= length) return Token(TokenType.EOF, "")

        val c = input[pos]
        return when (c) {
            '(' -> { pos++; Token(TokenType.LPAREN, "(") }
            ')' -> { pos++; Token(TokenType.RPAREN, ")") }
            '!' -> {
                if (matchNext('=')) {
                    Token(TokenType.BANGEQ, "!=")
                } else {
                    pos++
                    Token(TokenType.BANG, "!")
                }
            }
            '&' -> {
                if (matchNext('&')) {
                    Token(TokenType.AND, "&&")
                } else {
                    throw parseError("Unexpected character '&' at $pos")
                }
            }
            '|' -> {
                if (matchNext('|')) {
                    Token(TokenType.OR, "||")
                } else {
                    throw parseError("Unexpected character '|' at $pos")
                }
            }
            '=' -> {
                if (matchNext('=')) {
                    Token(TokenType.EQEQ, "==")
                } else {
                    throw parseError("Unexpected character '=' at $pos")
                }
            }
            '+' -> {
                pos++
                Token(TokenType.PLUS, "+")
            }
            '"' -> readString()
            else -> {
                when {
                    c.isDigit() -> readNumber()
                    c.isLetter() || c == '_' -> readIdentOrKeyword()
                    else -> throw parseError("Unexpected character '$c' at $pos")
                }
            }
        }
    }

    private fun skipWhitespace() {
        while (pos < length && input[pos].isWhitespace()) pos++
    }

    private fun matchNext(expected: Char): Boolean {
        return if (pos + 1 < length && input[pos + 1] == expected) {
            pos += 2
            true
        } else {
            false
        }
    }

    private fun readString(): Token {
        // current char is '"'
        pos++ // skip opening quote
        val start = pos
        val sb = StringBuilder()
        while (pos < length && input[pos] != '"') {
            val ch = input[pos]
            if (ch == '\' && pos + 1 < length) {
                val next = input[pos + 1]
                when (next) {
                    '\' -> { sb.append('\'); pos += 2 }
                    '"' -> { sb.append('"'); pos += 2 }
                    'n' -> { sb.append('\n'); pos += 2 }
                    't' -> { sb.append('\t'); pos += 2 }
                    else -> { sb.append(next); pos += 2 }
                }
            } else {
                sb.append(ch)
                pos++
            }
        }
        if (pos >= length || input[pos] != '"') {
            throw parseError("Unterminated string literal starting at $start")
        }
        pos++ // skip closing quote
        return Token(TokenType.STRING, sb.toString())
    }

    private fun readNumber(): Token {
        val start = pos
        while (pos < length && (input[pos].isDigit() || input[pos] == '.')) {
            pos++
        }
        val text = input.substring(start, pos)
        return Token(TokenType.NUMBER, text)
    }

    private fun readIdentOrKeyword(): Token {
        val start = pos
        while (pos < length && (input[pos].isLetterOrDigit() || input[pos] == '_' )) {
            pos++
        }
        val text = input.substring(start, pos)
        return when (text) {
            "true" -> Token(TokenType.TRUE, text)
            "false" -> Token(TokenType.FALSE, text)
            else -> Token(TokenType.IDENT, text)
        }
    }

    private fun parseError(message: String): RuntimeException =
        RuntimeException("Expression parse error: $message")
}

class ExpressionParser {
    private lateinit var tokens: List<Token>
    private var index: Int = 0

    fun parse(input: String): Expr {
        val lexer = Lexer(input)
        val list = mutableListOf<Token>()
        while (true) {
            val t = lexer.nextToken()
            list += t
            if (t.type == TokenType.EOF) break
        }
        tokens = list
        index = 0
        val expr = parseOr()
        expect(TokenType.EOF)
        return expr
    }

    private fun current(): Token = tokens[index]

    private fun consume(): Token = tokens[index++]

    private fun match(type: TokenType): Boolean {
        if (current().type == type) {
            index++
            return true
        }
        return false
    }

    private fun expect(type: TokenType): Token {
        val t = current()
        if (t.type != type) {
            throw RuntimeException("Expected token $type but found ${t.type}")
        }
        index++
        return t
    }

    // orExpr := andExpr ( "||" andExpr )*
    private fun parseOr(): Expr {
        var expr = parseAnd()
        while (current().type == TokenType.OR) {
            consume()
            val right = parseAnd()
            expr = Expr.Binary(expr, BinaryOp.OR, right)
        }
        return expr
    }

    // andExpr := equality ( "&&" equality )*
    private fun parseAnd(): Expr {
        var expr = parseEquality()
        while (current().type == TokenType.AND) {
            consume()
            val right = parseEquality()
            expr = Expr.Binary(expr, BinaryOp.AND, right)
        }
        return expr
    }

    // equality := addition (("==" | "!=") addition)*
    private fun parseEquality(): Expr {
        var expr = parseAddition()
        while (current().type == TokenType.EQEQ || current().type == TokenType.BANGEQ) {
            val opToken = consume()
            val right = parseAddition()
            val op = if (opToken.type == TokenType.EQEQ) BinaryOp.EQ else BinaryOp.NEQ
            expr = Expr.Binary(expr, op, right)
        }
        return expr
    }

    // addition := unary ( "+" unary )*
    private fun parseAddition(): Expr {
        var expr = parseUnary()
        while (current().type == TokenType.PLUS) {
            consume()
            val right = parseUnary()
            expr = Expr.Binary(expr, BinaryOp.PLUS, right)
        }
        return expr
    }

    // unary := "!" unary | primary
    private fun parseUnary(): Expr {
        return if (current().type == TokenType.BANG) {
            consume()
            val inner = parseUnary()
            Expr.Unary(UnaryOp.NOT, inner)
        } else {
            parsePrimary()
        }
    }

    // primary := literal | variable | "(" expr ")"
    private fun parsePrimary(): Expr {
        return when (val t = current()) {
            is Token -> when (t.type) {
                TokenType.TRUE -> {
                    consume()
                    Expr.Literal(Value.Bool(true))
                }
                TokenType.FALSE -> {
                    consume()
                    Expr.Literal(Value.Bool(false))
                }
                TokenType.NUMBER -> {
                    consume()
                    Expr.Literal(Value.Num(t.text.toDouble()))
                }
                TokenType.STRING -> {
                    consume()
                    Expr.Literal(Value.Str(t.text))
                }
                TokenType.IDENT -> {
                    consume()
                    Expr.Variable(t.text)
                }
                TokenType.LPAREN -> {
                    consume()
                    val inner = parseOr()
                    expect(TokenType.RPAREN)
                    inner
                }
                else -> throw RuntimeException("Unexpected token in expression: ${t.type}")
            }
        }
    }
}
