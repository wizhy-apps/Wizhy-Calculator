package `in`.wizhy.calculator.domain.math

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure-Kotlin deterministic mathematical expression parser and evaluator.
 * Uses recursive descent with BigDecimal (DECIMAL128) precision for arithmetic
 * and controlled transcendental evaluation — never eval/JS.
 */
object MathEngine {
  private val MC = MathContext.DECIMAL128
  private val TRANSCENDENTAL_MC = MathContext(12)
  private val HUNDRED = BigDecimal(100)
  private val PI_BD = BigDecimal("3.1415926535897932384626433832795029")
  private val E_BD = BigDecimal("2.7182818284590452353602874713526625")
  private const val MAX_FACTORIAL = 500
  private const val TRIG_ZERO_EPSILON = 1e-12

  private sealed interface Token {
    data class Number(val text: String) : Token

    data class Op(val symbol: Char) : Token

    data class Func(val name: String) : Token

    data class Const(val name: String) : Token

    data object LParen : Token

    data object RParen : Token

    data object Comma : Token

    data object Percent : Token

    data object Factorial : Token
  }

  private sealed interface Expr {
    data class Literal(val value: BigDecimal) : Expr

    data class UnaryMinus(val inner: Expr) : Expr

    data class Percent(val inner: Expr) : Expr

    data class Factorial(val inner: Expr) : Expr

    data class Call(val name: String, val args: List<Expr>) : Expr

    data class Binary(val op: Char, val left: Expr, val right: Expr) : Expr
  }

  private class ParseException(message: String) : RuntimeException(message)

  private class EvalException(message: String) : RuntimeException(message)

  private val supportedFunctions =
    setOf("sin", "cos", "tan", "asin", "acos", "atan", "log", "ln", "sqrt", "abs", "root")

  fun evaluate(
    rawExpression: String,
    angleMode: AngleMode = AngleMode.DEG,
    precision: Int? = null,
    useGrouping: Boolean = false,
  ): EvalResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) {
      return EvalResult.Error("Empty expression")
    }

    return try {
      val tokens = tokenize(trimmed)
      val parser = Parser(tokens)
      val ast = parser.parse()
      val value = eval(ast, angleMode)
      EvalResult.Success(
        value = value,
        formatted = NumberFormatter.format(value, precision = precision, useGrouping = useGrouping),
      )
    } catch (e: ParseException) {
      EvalResult.Error(e.message ?: "Invalid expression")
    } catch (e: EvalException) {
      EvalResult.Error(e.message ?: "Math error")
    } catch (_: ArithmeticException) {
      EvalResult.Error("Result out of range")
    }
  }

  private fun needsImplicitMulBeforeValue(prev: Token?): Boolean =
    prev is Token.Number ||
      prev is Token.RParen ||
      prev is Token.Percent ||
      prev is Token.Factorial ||
      prev is Token.Const

  private fun tokenize(input: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < input.length) {
      val ch = input[i]
      when {
        ch.isWhitespace() -> i++
        ch.isDigit() || ch == '.' -> {
          val start = i
          var dotCount = 0
          while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
            if (input[i] == '.') dotCount++
            if (dotCount > 1) throw ParseException("Invalid number")
            i++
          }
          // Optional scientific notation exponent: E+6, E-6, E6
          if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
            var expIdx = i + 1
            if (expIdx < input.length && (input[expIdx] == '+' || input[expIdx] == '-')) {
              expIdx++
            }
            if (expIdx < input.length && input[expIdx].isDigit()) {
              i = expIdx
              while (i < input.length && input[i].isDigit()) {
                i++
              }
            }
          }
          val numText = input.substring(start, i)
          if (numText == ".") throw ParseException("Invalid number")
          if (needsImplicitMulBeforeValue(tokens.lastOrNull())) {
            tokens.add(Token.Op('*'))
          }
          tokens.add(Token.Number(numText))
        }
        ch == 'π' -> {
          if (needsImplicitMulBeforeValue(tokens.lastOrNull())) {
            tokens.add(Token.Op('*'))
          }
          tokens.add(Token.Const("pi"))
          i++
        }
        ch == '√' -> {
          if (needsImplicitMulBeforeValue(tokens.lastOrNull())) {
            tokens.add(Token.Op('*'))
          }
          tokens.add(Token.Func("sqrt"))
          i++
        }
        ch.isLetter() -> {
          val start = i
          while (i < input.length && input[i].isLetter()) {
            i++
          }
          val ident = input.substring(start, i).lowercase()
          if (needsImplicitMulBeforeValue(tokens.lastOrNull())) {
            tokens.add(Token.Op('*'))
          }
          when {
            ident == "pi" || ident == "e" -> tokens.add(Token.Const(ident))
            ident in supportedFunctions -> tokens.add(Token.Func(ident))
            else -> throw ParseException("Unknown function: $ident")
          }
        }
        ch == '+' -> {
          tokens.add(Token.Op('+'))
          i++
        }
        ch == '-' || ch == '−' -> {
          tokens.add(Token.Op('-'))
          i++
        }
        ch == '*' || ch == '×' -> {
          tokens.add(Token.Op('*'))
          i++
        }
        ch == '/' || ch == '÷' -> {
          tokens.add(Token.Op('/'))
          i++
        }
        ch == '^' -> {
          tokens.add(Token.Op('^'))
          i++
        }
        ch == '%' -> {
          tokens.add(Token.Percent)
          i++
        }
        ch == '!' -> {
          tokens.add(Token.Factorial)
          i++
        }
        ch == ',' -> {
          tokens.add(Token.Comma)
          i++
        }
        ch == '(' -> {
          if (needsImplicitMulBeforeValue(tokens.lastOrNull())) {
            tokens.add(Token.Op('*'))
          }
          tokens.add(Token.LParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RParen)
          i++
        }
        else -> throw ParseException("Invalid character: $ch")
      }
    }
    return tokens
  }

  private class Parser(private val tokens: List<Token>) {
    private var pos = 0

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token = tokens[pos++]

    fun parse(): Expr {
      if (tokens.isEmpty()) throw ParseException("Empty expression")
      val expr = parseAddSub()
      if (pos < tokens.size) {
        val leftover = peek()
        if (leftover is Token.RParen) {
          throw ParseException("Invalid parentheses")
        }
        throw ParseException("Invalid expression")
      }
      return expr
    }

    private fun parseAddSub(): Expr {
      var left = parseMulDiv()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
          consume()
          val right = parseMulDiv()
          left = Expr.Binary(next.symbol, left, right)
        } else {
          break
        }
      }
      return left
    }

    private fun parseMulDiv(): Expr {
      var left = parseUnary()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '*' || next.symbol == '/')) {
          consume()
          val right = parseUnary()
          left = Expr.Binary(next.symbol, left, right)
        } else {
          break
        }
      }
      return left
    }

    private fun parseUnary(): Expr {
      val next = peek()
      if (next is Token.Op && next.symbol == '+') {
        consume()
        return parseUnary()
      }
      if (next is Token.Op && next.symbol == '-') {
        consume()
        return Expr.UnaryMinus(parseUnary())
      }
      return parsePower()
    }

    private fun parsePower(): Expr {
      val base = parsePostfix()
      val next = peek()
      if (next is Token.Op && next.symbol == '^') {
        consume()
        val exponent = parseUnary()
        return Expr.Binary('^', base, exponent)
      }
      return base
    }

    private fun parsePostfix(): Expr {
      var expr = parsePrimary()
      while (true) {
        when (peek()) {
          is Token.Percent -> {
            consume()
            expr = Expr.Percent(expr)
          }
          is Token.Factorial -> {
            consume()
            expr = Expr.Factorial(expr)
          }
          else -> break
        }
      }
      return expr
    }

    private fun parsePrimary(): Expr {
      val next = peek() ?: throw ParseException("Invalid expression")
      return when (next) {
        is Token.Number -> {
          consume()
          val bd = next.text.toBigDecimalOrNull() ?: throw ParseException("Invalid number")
          Expr.Literal(bd)
        }
        is Token.Const -> {
          consume()
          when (next.name) {
            "pi" -> Expr.Literal(PI_BD)
            "e" -> Expr.Literal(E_BD)
            else -> throw ParseException("Unknown constant")
          }
        }
        is Token.Func -> {
          consume()
          if (peek() is Token.LParen) {
            consume()
            if (peek() is Token.RParen) {
              throw ParseException("Empty parentheses")
            }
            val args = mutableListOf<Expr>()
            args.add(parseAddSub())
            while (peek() is Token.Comma) {
              consume()
              args.add(parseAddSub())
            }
            if (peek() !is Token.RParen) {
              throw ParseException("Invalid parentheses")
            }
            consume()
            Expr.Call(next.name, args)
          } else {
            // Allow shorthand like √144 without parentheses
            Expr.Call(next.name, listOf(parseUnary()))
          }
        }
        Token.LParen -> {
          consume()
          if (peek() is Token.RParen) {
            throw ParseException("Empty parentheses")
          }
          val inner = parseAddSub()
          if (peek() !is Token.RParen) {
            throw ParseException("Invalid parentheses")
          }
          consume()
          inner
        }
        Token.RParen -> throw ParseException("Invalid parentheses")
        else -> throw ParseException("Invalid expression")
      }
    }
  }

  private fun eval(expr: Expr, angleMode: AngleMode): BigDecimal {
    return when (expr) {
      is Expr.Literal -> expr.value
      is Expr.UnaryMinus -> eval(expr.inner, angleMode).negate(MC)
      is Expr.Percent -> eval(expr.inner, angleMode).divide(HUNDRED, MC)
      is Expr.Factorial -> evalFactorial(eval(expr.inner, angleMode))
      is Expr.Call -> evalFunction(expr.name, expr.args.map { eval(it, angleMode) }, angleMode)
      is Expr.Binary -> {
        val l = eval(expr.left, angleMode)
        when (expr.op) {
          '+' -> {
            if (expr.right is Expr.Percent) {
              val pct = eval(expr.right.inner, angleMode)
              l.add(l.multiply(pct, MC).divide(HUNDRED, MC), MC)
            } else {
              l.add(eval(expr.right, angleMode), MC)
            }
          }
          '-' -> {
            if (expr.right is Expr.Percent) {
              val pct = eval(expr.right.inner, angleMode)
              l.subtract(l.multiply(pct, MC).divide(HUNDRED, MC), MC)
            } else {
              l.subtract(eval(expr.right, angleMode), MC)
            }
          }
          '*' -> l.multiply(eval(expr.right, angleMode), MC)
          '/' -> {
            val r = eval(expr.right, angleMode)
            if (r.compareTo(BigDecimal.ZERO) == 0) {
              throw EvalException("Cannot divide by zero")
            }
            l.divide(r, MC)
          }
          '^' -> evalPower(l, eval(expr.right, angleMode))
          else -> throw EvalException("Unknown operator")
        }
      }
    }
  }

  private fun evalFactorial(value: BigDecimal): BigDecimal {
    val stripped = value.stripTrailingZeros()
    if (stripped.scale() > 0 || stripped < BigDecimal.ZERO) {
      throw EvalException("Invalid factorial")
    }
    val n =
      try {
        stripped.intValueExact()
      } catch (_: ArithmeticException) {
        throw EvalException("Result out of range")
      }
    if (n > MAX_FACTORIAL) {
      throw EvalException("Result out of range")
    }
    var acc = BigDecimal.ONE
    for (i in 2..n) {
      acc = acc.multiply(BigDecimal(i), MC)
    }
    return acc
  }

  private fun evalPower(base: BigDecimal, exponent: BigDecimal): BigDecimal {
    val strippedExp = exponent.stripTrailingZeros()
    if (strippedExp.scale() <= 0) {
      val intExp = strippedExp.toInt()
      if (abs(intExp) <= 999999 && exponent.compareTo(BigDecimal(intExp)) == 0) {
        if (base.compareTo(BigDecimal.ZERO) == 0 && intExp < 0) {
          throw EvalException("Cannot divide by zero")
        }
        return base.pow(intExp, MC)
      }
    }
    val d = base.toDouble().pow(exponent.toDouble())
    return cleanDouble(d)
  }

  private fun evalFunction(
    name: String,
    args: List<BigDecimal>,
    angleMode: AngleMode,
  ): BigDecimal {
    if (name == "root") {
      if (args.size != 2) throw ParseException("root requires 2 arguments")
      val n = args[0]
      val x = args[1]
      if (n.compareTo(BigDecimal.ZERO) == 0) throw EvalException("Invalid root")
      val nDouble = n.toDouble()
      val xDouble = x.toDouble()
      if (xDouble < 0.0) {
        val isOddInt = n.stripTrailingZeros().scale() <= 0 && n.toLong() % 2L != 0L
        if (!isOddInt) throw EvalException("Domain error")
        return cleanDouble(-((-xDouble).pow(1.0 / nDouble)))
      }
      return cleanDouble(xDouble.pow(1.0 / nDouble))
    }

    if (args.size != 1) throw ParseException("$name requires 1 argument")
    val x = args[0]
    val xd = x.toDouble()

    return when (name) {
      "abs" -> x.abs()
      "sqrt" -> {
        if (x < BigDecimal.ZERO) throw EvalException("Domain error")
        cleanDouble(sqrt(xd))
      }
      "log" -> {
        if (x <= BigDecimal.ZERO) throw EvalException("Domain error")
        cleanDouble(log10(xd))
      }
      "ln" -> {
        if (x <= BigDecimal.ZERO) throw EvalException("Domain error")
        cleanDouble(ln(xd))
      }
      "sin" -> cleanTrig(sin(toRadians(xd, angleMode)))
      "cos" -> cleanTrig(cos(toRadians(xd, angleMode)))
      "tan" -> {
        val rad = toRadians(xd, angleMode)
        if (abs(cos(rad)) < TRIG_ZERO_EPSILON) throw EvalException("Undefined")
        cleanTrig(tan(rad))
      }
      "asin" -> {
        if (xd < -1.0 || xd > 1.0) throw EvalException("Domain error")
        cleanTrig(fromRadians(asin(xd), angleMode))
      }
      "acos" -> {
        if (xd < -1.0 || xd > 1.0) throw EvalException("Domain error")
        cleanTrig(fromRadians(acos(xd), angleMode))
      }
      "atan" -> cleanTrig(fromRadians(atan(xd), angleMode))
      else -> throw ParseException("Unknown function: $name")
    }
  }

  private fun toRadians(value: Double, angleMode: AngleMode): Double =
    if (angleMode == AngleMode.DEG) Math.toRadians(value) else value

  private fun fromRadians(radians: Double, angleMode: AngleMode): Double =
    if (angleMode == AngleMode.DEG) Math.toDegrees(radians) else radians

  private fun cleanTrig(value: Double): BigDecimal {
    if (value.isNaN() || value.isInfinite()) throw EvalException("Math error")
    val snapped = if (abs(value) < TRIG_ZERO_EPSILON) 0.0 else value
    return BigDecimal.valueOf(snapped).round(TRANSCENDENTAL_MC).stripTrailingZeros()
  }

  private fun cleanDouble(value: Double): BigDecimal {
    if (value.isNaN()) throw EvalException("Domain error")
    if (value.isInfinite()) throw EvalException("Result out of range")
    return BigDecimal.valueOf(value).round(TRANSCENDENTAL_MC).stripTrailingZeros()
  }
}
