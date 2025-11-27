package com.example.bdui.core

private enum class TokenType {
    // Literals and identifiers
    IDENT, STRING, NUMBER, TRUE, FALSE,
    
    // Logical operators
    AND,        // &&
    OR,         // ||
    BANG,       // !
    
    // Comparison operators
    EQEQ,       // ==
    BANGEQ,     // !=
    LT,         // <
    GT,         // >
    LTE,        // <=
    GTE,        // >=
    
    // Arithmetic operators
    PLUS,       // +
    MINUS,      // -
    STAR,       // *
    SLASH,      // /
    PERCENT,    // %
    
    // Ternary operator
    QUESTION,   // ?
    COLON,      // :
    
    // Grouping and function calls
    LPAREN,     // (
    RPAREN,     // )
    COMMA,      // ,
    
    // Member access
    DOT,        // .
    LBRACKET,   // [
    RBRACKET,   // ]
    
    // End of input
    EOF
}

private data class Token(val type: TokenType, val text: String)

/**
 * Lexer for tokenizing BDUI expressions.
 */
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
            '[' -> { pos++; Token(TokenType.LBRACKET, "[") }
            ']' -> { pos++; Token(TokenType.RBRACKET, "]") }
            ',' -> { pos++; Token(TokenType.COMMA, ",") }
            '.' -> { pos++; Token(TokenType.DOT, ".") }
            '+' -> { pos++; Token(TokenType.PLUS, "+") }
            '-' -> { pos++; Token(TokenType.MINUS, "-") }
            '*' -> { pos++; Token(TokenType.STAR, "*") }
            '/' -> { pos++; Token(TokenType.SLASH, "/") }
            '%' -> { pos++; Token(TokenType.PERCENT, "%") }
            '?' -> { pos++; Token(TokenType.QUESTION, "?") }
            ':' -> { pos++; Token(TokenType.COLON, ":") }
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
                    throw parseError("Unexpected character '&' at $pos, expected '&&'")
                }
            }
            '|' -> {
                if (matchNext('|')) {
                    Token(TokenType.OR, "||")
                } else {
                    throw parseError("Unexpected character '|' at $pos, expected '||'")
                }
            }
            '=' -> {
                if (matchNext('=')) {
                    Token(TokenType.EQEQ, "==")
                } else {
                    throw parseError("Unexpected character '=' at $pos, expected '=='")
                }
            }
            '<' -> {
                if (matchNext('=')) {
                    Token(TokenType.LTE, "<=")
                } else {
                    pos++
                    Token(TokenType.LT, "<")
                }
            }
            '>' -> {
                if (matchNext('=')) {
                    Token(TokenType.GTE, ">=")
                } else {
                    pos++
                    Token(TokenType.GT, ">")
                }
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
        pos++ // skip opening quote
        val sb = StringBuilder()
        val start = pos
        while (pos < length && input[pos] != '"') {
            val ch = input[pos]
            if (ch == '\\' && pos + 1 < length) {
                val next = input[pos + 1]
                when (next) {
                    '\\' -> { sb.append('\\'); pos += 2 }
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
        while (pos < length && (input[pos].isLetterOrDigit() || input[pos] == '_')) {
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

/**
 * Recursive-descent parser for BDUI expressions.
 * 
 * Grammar (from lowest to highest precedence):
 * ```
 * expression     := ternary
 * ternary        := orExpr ("?" ternary ":" ternary)?
 * orExpr         := andExpr ( "||" andExpr )*
 * andExpr        := equality ( "&&" equality )*
 * equality       := comparison (("==" | "!=") comparison)*
 * comparison     := additive (("<" | ">" | "<=" | ">=") additive)*
 * additive       := multiplicative (("+" | "-") multiplicative)*
 * multiplicative := unary (("*" | "/" | "%") unary)*
 * unary          := ("!" | "-") unary | primary
 * primary        := literal | functionCall | variable | "(" expression ")"
 * functionCall   := IDENT "(" (expression ("," expression)*)? ")"
 * ```
 * 
 * Note: Ternary operator is right-associative:
 * `a ? b : c ? d : e` parses as `a ? b : (c ? d : e)`
 * 
 * Built-in functions: len, upper, lower, trim, contains, startsWith, endsWith,
 * substring, replace, concat, abs, round, floor, ceil, min, max, sqrt, pow,
 * format, formatNumber, if, default, isNull, and more.
 */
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
        val expr = parseTernary()
        expect(TokenType.EOF)
        return expr
    }

    private fun current(): Token = tokens[index]

    private fun consume(): Token = tokens[index++]

    private fun expect(type: TokenType): Token {
        val t = current()
        if (t.type != type) {
            throw RuntimeException("Expected token $type but found ${t.type}")
        }
        index++
        return t
    }

    // ternary := orExpr ("?" ternary ":" ternary)?
    // Right-associative
    private fun parseTernary(): Expr {
        val condition = parseOr()
        
        return if (current().type == TokenType.QUESTION) {
            consume() // consume '?'
            val thenExpr = parseTernary() // right-associative
            expect(TokenType.COLON)
            val elseExpr = parseTernary() // right-associative
            Expr.Ternary(condition, thenExpr, elseExpr)
        } else {
            condition
        }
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

    // equality := comparison (("==" | "!=") comparison)*
    private fun parseEquality(): Expr {
        var expr = parseComparison()
        while (current().type == TokenType.EQEQ || current().type == TokenType.BANGEQ) {
            val opToken = consume()
            val right = parseComparison()
            val op = if (opToken.type == TokenType.EQEQ) BinaryOp.EQ else BinaryOp.NEQ
            expr = Expr.Binary(expr, op, right)
        }
        return expr
    }

    // comparison := additive (("<" | ">" | "<=" | ">=") additive)*
    private fun parseComparison(): Expr {
        var expr = parseAdditive()
        while (current().type in listOf(TokenType.LT, TokenType.GT, TokenType.LTE, TokenType.GTE)) {
            val opToken = consume()
            val right = parseAdditive()
            val op = when (opToken.type) {
                TokenType.LT -> BinaryOp.LT
                TokenType.GT -> BinaryOp.GT
                TokenType.LTE -> BinaryOp.LTE
                TokenType.GTE -> BinaryOp.GTE
                else -> throw RuntimeException("Unexpected comparison operator")
            }
            expr = Expr.Binary(expr, op, right)
        }
        return expr
    }

    // additive := multiplicative (("+" | "-") multiplicative)*
    private fun parseAdditive(): Expr {
        var expr = parseMultiplicative()
        while (current().type == TokenType.PLUS || current().type == TokenType.MINUS) {
            val opToken = consume()
            val right = parseMultiplicative()
            val op = if (opToken.type == TokenType.PLUS) BinaryOp.PLUS else BinaryOp.MINUS
            expr = Expr.Binary(expr, op, right)
        }
        return expr
    }

    // multiplicative := unary (("*" | "/" | "%") unary)*
    private fun parseMultiplicative(): Expr {
        var expr = parseUnary()
        while (current().type in listOf(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
            val opToken = consume()
            val right = parseUnary()
            val op = when (opToken.type) {
                TokenType.STAR -> BinaryOp.MUL
                TokenType.SLASH -> BinaryOp.DIV
                TokenType.PERCENT -> BinaryOp.MOD
                else -> throw RuntimeException("Unexpected multiplicative operator")
            }
            expr = Expr.Binary(expr, op, right)
        }
        return expr
    }

    // unary := ("!" | "-") unary | primary
    private fun parseUnary(): Expr {
        return when (current().type) {
            TokenType.BANG -> {
                consume()
                val inner = parseUnary()
                Expr.Unary(UnaryOp.NOT, inner)
            }
            TokenType.MINUS -> {
                consume()
                val inner = parseUnary()
                Expr.Unary(UnaryOp.MINUS, inner)
            }
            else -> parsePrimary()
        }
    }

    // primary := literal | functionCall | variable | "(" expression ")"
    // functionCall := IDENT "(" (expression ("," expression)*)? ")"
    private fun parsePrimary(): Expr {
        val t = current()
        var expr = when (t.type) {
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
                // Check if this is a function call
                if (current().type == TokenType.LPAREN) {
                    parseFunctionCall(t.text)
                } else {
                    Expr.Variable(t.text)
                }
            }
            TokenType.LPAREN -> {
                consume()
                val inner = parseTernary() // Allow full expression inside parens
                expect(TokenType.RPAREN)
                inner
            }
            else -> throw RuntimeException("Unexpected token in expression: ${t.type}")
        }
        
        // Parse postfix operators: .member, [index]
        expr = parsePostfix(expr)
        
        return expr
    }
    
    // postfix := primary (("." IDENT) | ("[" expression "]"))*
    private fun parsePostfix(expr: Expr): Expr {
        var result = expr
        
        while (true) {
            when (current().type) {
                TokenType.DOT -> {
                    consume() // consume '.'
                    val memberToken = expect(TokenType.IDENT)
                    result = Expr.MemberAccess(result, memberToken.text)
                }
                TokenType.LBRACKET -> {
                    consume() // consume '['
                    val indexExpr = parseTernary()
                    expect(TokenType.RBRACKET)
                    result = Expr.IndexAccess(result, indexExpr)
                }
                else -> break
            }
        }
        
        return result
    }
    
    // functionCall := "(" (expression ("," expression)*)? ")"
    private fun parseFunctionCall(name: String): Expr {
        expect(TokenType.LPAREN)
        val args = mutableListOf<Expr>()
        
        // Check for empty argument list
        if (current().type != TokenType.RPAREN) {
            args.add(parseTernary())
            
            while (current().type == TokenType.COMMA) {
                consume() // consume ','
                args.add(parseTernary())
            }
        }
        
        expect(TokenType.RPAREN)
        return Expr.FunctionCall(name, args)
    }
}
