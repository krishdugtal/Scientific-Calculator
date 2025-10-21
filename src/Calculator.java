import java.util.*;

/**
 * Calculator engine: tokenizes expressions, converts to RPN using the
 * shunting-yard algorithm, and evaluates RPN. Supports basic arithmetic,
 * unary operators, parentheses and common scientific functions.
 */
public class Calculator {

    private static final Map<String, Integer> PRECEDENCE = new HashMap<>();
    private static final Map<String, Boolean> RIGHT_ASSOC = new HashMap<>();

    static {
        PRECEDENCE.put("+", 2);
        PRECEDENCE.put("-", 2);
        PRECEDENCE.put("*", 3);
        PRECEDENCE.put("/", 3);
        PRECEDENCE.put("%", 3);
        PRECEDENCE.put("^", 4);

        RIGHT_ASSOC.put("^", true);
    }

    public static double evaluate(String expr) {
        List<String> tokens = tokenize(expr);
        List<String> rpn = toRPN(tokens);
        return evalRPN(rpn);
    }

    private static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) continue;
            if (isOperatorChar(c) || c == '(' || c == ')') {
                if (cur.length() > 0) {
                    out.add(cur.toString());
                    cur.setLength(0);
                }
                out.add(String.valueOf(c));
            } else if (Character.isLetter(c)) {
                cur.append(c);
                int j = i+1;
                while (j < n && Character.isLetter(s.charAt(j))) {
                    cur.append(s.charAt(j));
                    j++;
                }
                i = j-1;
                out.add(cur.toString());
                cur.setLength(0);
            } else if (Character.isDigit(c) || c == '.') {
                cur.append(c);
                int j = i+1;
                while (j < n && (Character.isDigit(s.charAt(j)) || s.charAt(j)=='.' || s.charAt(j)=='e' || s.charAt(j)=='E' || ((s.charAt(j)=='+'||s.charAt(j)=='-') && (s.charAt(j-1)=='e' || s.charAt(j-1)=='E')) )) {
                    cur.append(s.charAt(j));
                    j++;
                }
                i = j-1;
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                out.add(String.valueOf(c));
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        List<String> fixed = new ArrayList<>();
        String prev = null;
        for (String t : out) {
            if ((t.equals("+") || t.equals("-")) && (prev == null || prev.equals("(") || isOperator(prev))) {
                fixed.add("0");
            }
            fixed.add(t);
            prev = t;
        }
        return fixed;
    }

    private static boolean isOperatorChar(char c) {
        return c=='+'||c=='-'||c=='*'||c=='/'||c=='^'||c=='%';
    }

    private static boolean isOperator(String s) {
        return PRECEDENCE.containsKey(s);
    }

    private static List<String> toRPN(List<String> tokens) {
        List<String> out = new ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();
        for (String t : tokens) {
            if (isNumber(t)) {
                out.add(t);
            } else if (isFunction(t)) {
                stack.push(t);
            } else if (isOperator(t)) {
                while (!stack.isEmpty() && (isOperator(stack.peek()) || isFunction(stack.peek()))) {
                    String top = stack.peek();
                    if (isOperator(top) && (
                        ( !RIGHT_ASSOC.getOrDefault(t, false) && PRECEDENCE.get(t) <= PRECEDENCE.get(top)) ||
                        ( RIGHT_ASSOC.getOrDefault(t, false) && PRECEDENCE.get(t) < PRECEDENCE.get(top))
                    )) {
                        out.add(stack.pop());
                        continue;
                    }
                    break;
                }
                stack.push(t);
            } else if (t.equals("(")) {
                stack.push(t);
            } else if (t.equals(")")) {
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    out.add(stack.pop());
                }
                if (!stack.isEmpty() && stack.peek().equals("(")) stack.pop();
                if (!stack.isEmpty() && isFunction(stack.peek())) out.add(stack.pop());
            } else if (isConstant(t)) {
                out.add(t);
            } else {
                out.add(t);
            }
        }
        while (!stack.isEmpty()) out.add(stack.pop());
        return out;
    }

    private static boolean isFunction(String s) {
        String lower = s.toLowerCase();
        switch (lower) {
            case "sin": case "cos": case "tan": case "asin": case "acos": case "atan":
            case "sqrt": case "log": case "ln": case "abs": case "exp": case "floor": case "ceil":
                return true;
            default:
                return false;
        }
    }

    private static boolean isConstant(String s) {
        String lower = s.toLowerCase();
        return lower.equals("pi") || lower.equals("e");
    }

    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (Exception ex) { return false; }
    }

    private static double evalRPN(List<String> rpn) {
        Deque<Double> st = new ArrayDeque<>();
        for (String t : rpn) {
            if (isNumber(t)) {
                st.push(Double.parseDouble(t));
            } else if (isConstant(t)) {
                if (t.equalsIgnoreCase("pi")) st.push(Math.PI);
                else if (t.equalsIgnoreCase("e")) st.push(Math.E);
            } else if (isFunction(t)) {
                if (st.isEmpty()) throw new IllegalArgumentException("Missing argument for function " + t);
                double a = st.pop();
                st.push(applyFunction(t, a));
            } else if (isOperator(t)) {
                if (st.size() < 2) throw new IllegalArgumentException("Missing operands for operator " + t);
                double b = st.pop();
                double a = st.pop();
                st.push(applyOperator(t, a, b));
            } else {
                throw new IllegalArgumentException("Unknown token in RPN: " + t);
            }
        }
        if (st.size() != 1) throw new IllegalArgumentException("Invalid expression");
        return st.pop();
    }

    private static double applyOperator(String op, double a, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return a / b;
            case "%": return a % b;
            case "^": return Math.pow(a, b);
            default: throw new IllegalArgumentException("Unknown operator " + op);
        }
    }

    private static double applyFunction(String fn, double a) {
        switch (fn.toLowerCase()) {
            case "sin": return Math.sin(a);
            case "cos": return Math.cos(a);
            case "tan": return Math.tan(a);
            case "asin": return Math.asin(a);
            case "acos": return Math.acos(a);
            case "atan": return Math.atan(a);
            case "sqrt": return Math.sqrt(a);
            case "log": return Math.log10(a);
            case "ln": return Math.log(a);
            case "abs": return Math.abs(a);
            case "exp": return Math.exp(a);
            case "floor": return Math.floor(a);
            case "ceil": return Math.ceil(a);
            default: throw new IllegalArgumentException("Unknown function " + fn);
        }
    }
}
