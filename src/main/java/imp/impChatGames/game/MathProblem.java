package imp.impChatGames.game;

import java.util.Random;

record MathProblem(String question, String answer) {

    static MathProblem generate(Random random, int lowerBound, int upperBound) {
        String operators = lowerBound == 0 && upperBound == 0 ? "+-*" : "+-*/";
        char operator = operators.charAt(random.nextInt(operators.length()));

        if (operator == '/') {
            return generateDivision(random, lowerBound, upperBound);
        }

        long left = random.nextLong(lowerBound, (long) upperBound + 1);
        long right = random.nextLong(lowerBound, (long) upperBound + 1);
        long answer = switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            default -> left * right;
        };
        return of(left, operator, right, answer);
    }

    static MathProblem custom(String expression) {
        try {
            String answer = MathExpression.evaluate(expression).stripTrailingZeros().toPlainString();
            return new MathProblem(expression.replace('*', 'x'), answer);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid math expression. Example /chatgame math 2.5 * 4.");
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("A math expression cannot divide by zero.");
        }
    }

    private static MathProblem generateDivision(Random random, int lowerBound, int upperBound) {
        boolean includesZero = lowerBound <= 0 && upperBound >= 0;
        long divisor = random.nextLong(lowerBound, (long) upperBound + (includesZero ? 0 : 1));
        if (includesZero && divisor >= 0) {
            divisor++;
        }

        // Pick a quotient whose product with the divisor stays within the operand bounds.
        long firstDividend = divisor > 0 ? lowerBound : upperBound;
        long lastDividend = divisor > 0 ? upperBound : lowerBound;
        long minQuotient = Math.ceilDiv(firstDividend, divisor);
        long maxQuotient = Math.floorDiv(lastDividend, divisor);
        long quotient = random.nextLong(minQuotient, maxQuotient + 1);
        return of(divisor * quotient, '/', divisor, quotient);
    }

    private static MathProblem of(long left, char operator, long right, long answer) {
        char displayOperator = operator == '*' ? 'x' : operator;
        String rightOperand = right < 0 ? "(" + right + ")" : Long.toString(right);
        return new MathProblem(left + " " + displayOperator + " " + rightOperand, Long.toString(answer));
    }
}
