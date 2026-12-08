package imp.impChatGames.game;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MathExpression {

    private static final Pattern DECIMAL = Pattern.compile("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)");

    private record Fraction(BigDecimal numerator, BigDecimal denominator) {

        private Fraction add(Fraction other, boolean subtract) {
            BigDecimal left = numerator.multiply(other.denominator);
            BigDecimal right = other.numerator.multiply(denominator);
            BigDecimal sum = subtract ? left.subtract(right) : left.add(right);
            return new Fraction(sum, denominator.multiply(other.denominator));
        }

        private Fraction multiply(Fraction other) {
            return new Fraction(numerator.multiply(other.numerator), denominator.multiply(other.denominator));
        }

        private Fraction divide(Fraction other) {
            if (other.numerator.signum() == 0) {
                throw new ArithmeticException("Division by zero");
            }
            return new Fraction(numerator.multiply(other.denominator), denominator.multiply(other.numerator));
        }

        private Fraction negate() {
            return new Fraction(numerator.negate(), denominator);
        }

        private BigDecimal decimalValue() {
            try {
                return numerator.divide(denominator);
            } catch (ArithmeticException exception) {
                // For a repeating result, round only the final decimal.
                return numerator.divide(denominator, MathContext.DECIMAL64);
            }
        }
    }

    private final String input;
    private final Matcher decimalMatcher;
    private int position;

    private MathExpression(String input) {
        this.input = input;
        this.decimalMatcher = DECIMAL.matcher(input);
    }

    static BigDecimal evaluate(String input) {
        MathExpression parser = new MathExpression(input);
        Fraction result = parser.readSum();
        parser.skipWhitespace();
        if (parser.position != input.length()) {
            throw new IllegalArgumentException("Unexpected input");
        }
        return result.decimalValue();
    }

    private Fraction readSum() {
        Fraction result = readProduct();
        while (true) {
            if (read('+')) {
                result = result.add(readProduct(), false);
            } else if (read('-')) {
                result = result.add(readProduct(), true);
            } else {
                return result;
            }
        }
    }

    private Fraction readProduct() {
        Fraction result = readOperand();
        while (true) {
            if (read('*')) {
                result = result.multiply(readOperand());
            } else if (read('/')) {
                result = result.divide(readOperand());
            } else {
                return result;
            }
        }
    }

    private Fraction readOperand() {
        if (read('+')) {
            return readOperand();
        }
        if (read('-')) {
            return readOperand().negate();
        }
        if (read('(')) {
            Fraction result = readSum();
            if (!read(')')) {
                throw new IllegalArgumentException("Missing closing parenthesis");
            }
            return result;
        }

        decimalMatcher.region(position, input.length());
        if (!decimalMatcher.lookingAt()) {
            throw new IllegalArgumentException("Expected a number");
        }
        position = decimalMatcher.end();
        return new Fraction(new BigDecimal(decimalMatcher.group()), BigDecimal.ONE);
    }

    private boolean read(char character) {
        skipWhitespace();
        if (position < input.length() && input.charAt(position) == character) {
            position++;
            return true;
        }
        return false;
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
            position++;
        }
    }
}
