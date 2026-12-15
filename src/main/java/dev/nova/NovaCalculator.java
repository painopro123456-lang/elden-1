package dev.nova;

/** Small arithmetic parser; accepts only numbers and basic arithmetic operators. */
public final class NovaCalculator {
    private NovaCalculator() {}

    public static double evaluate(String expression) {
        if (expression == null || expression.isBlank() || expression.length() > 160) {
            throw new IllegalArgumentException("enter a short arithmetic expression.");
        }
        Parser parser = new Parser(expression);
        double value = parser.expression();
        parser.skipSpaces();
        if (!parser.atEnd()) throw new IllegalArgumentException("unexpected character at position " + (parser.index + 1));
        if (!Double.isFinite(value)) throw new IllegalArgumentException("result is not finite.");
        return value;
    }

    private static final class Parser {
        private final String input;
        private int index;
        Parser(String input) { this.input = input; }

        double expression() {
            double value = term();
            while (true) {
                skipSpaces();
                if (take('+')) value += term();
                else if (take('-')) value -= term();
                else return value;
            }
        }

        double term() {
            double value = factor();
            while (true) {
                skipSpaces();
                if (take('*')) value *= factor();
                else if (take('/')) {
                    double divisor = factor();
                    if (divisor == 0.0) throw new IllegalArgumentException("division by zero.");
                    value /= divisor;
                } else return value;
            }
        }

        double factor() {
            skipSpaces();
            if (take('+')) return factor();
            if (take('-')) return -factor();
            if (take('(')) {
                double nested = expression();
                skipSpaces();
                if (!take(')')) throw new IllegalArgumentException("missing closing parenthesis.");
                return nested;
            }
            int start = index;
            while (!atEnd()) {
                char c = input.charAt(index);
                if ((c >= '0' && c <= '9') || c == '.') index++;
                else break;
            }
            if (start == index) throw new IllegalArgumentException("expected a number.");
            try { return Double.parseDouble(input.substring(start, index)); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("invalid number."); }
        }

        void skipSpaces() { while (!atEnd() && Character.isWhitespace(input.charAt(index))) index++; }
        boolean take(char c) { if (!atEnd() && input.charAt(index) == c) { index++; return true; } return false; }
        boolean atEnd() { return index >= input.length(); }
    }
}
