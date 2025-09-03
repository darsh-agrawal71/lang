package cmd;

import java.util.*;

public class Globals {
    public static final int RAM_MAX = 2048;
    public static final Scanner STDIN = new Scanner(System.in);
    public static final String
            $ = "$",
            $$ = "$$",
            $$$ = "$$$",
            PI = "@PI",
            E = "@E",
            SP = "@SP",
            X = "@X",
            Y = "@Y",
            Z = "@Z"
    ;
    private static final HashMap<String, Double> identifiers = new HashMap<>();
    private static final HashMap<String, Integer> labels = new HashMap<>();
    private static final HashMap<String, String> strings = new HashMap<>();
    private static final Stack<Integer> pcstack = new Stack<>();
    private static final Stack<Double> stack = new Stack<>();
    private static final ArrayList<String> consts = new ArrayList<>();
    private static final ArrayList<String> includes = new ArrayList<>();
    public static final double[] RAM = new double[RAM_MAX];
    public static int PC = 0;

    public static double pushHistory(double _$) {
        set($$$, get($$));
        set($$, get($));
        set($, _$);
        return _$;
    }

    public static double $() {
        return identifiers.get($);
    }

    public static double get(String name) {
        if (name.startsWith("@")) name = name.toUpperCase();
        return identifiers.get(name);
    }

    public static void set(String name, double value) {
        if (!isDeclaredIdentifier(name)) return;
        if (name.startsWith("@")) name = name.toUpperCase();
        if (!consts.contains(name)) identifiers.put(name, value);
    }

    public static void deflbl(String name) {
        deflbl(name, PC);
    }

    public static void deflbl(String name, int PC) {
        if (isDefinedLabelName(name)) return;
        if (invalidLabelName(name)) return;
        labels.put(name, PC);
    }

    public static int getlbl(String name) {
        return labels.get(name);
    }

    public static void declconst(String name, double value) {
        decl(name, value, true);
    }

    public static void declvar(String name) {
        declvar(name, 0.0);
    }

    public static void declvar(String name, double value) {
        decl(name, value, false);
    }

    public static void declunsafe(String name, double value, boolean constant) {
        if (constant) consts.add(name);
        identifiers.put(name, value);
    }

    private static void decl(String name, double value, boolean constant) {
        if (!isValidVariableName(name)) return;
        if (constant) consts.add(name);
        identifiers.put(name, value);
    }

    public static boolean isValidString(String str) {
        return str.startsWith("\"") && str.endsWith("\"");
    }
    public static String stripQuotes(String str) {
        return str.substring(1, str.length() -1);
    }

    public static double getmemaddr(double addr){
        return RAM[Math.toIntExact(Math.round(Math.abs(addr)))];
    }

    public static void setmemaddr(double addr, double value) {
        RAM[Math.toIntExact(Math.round(Math.abs(addr)))] = value;
    }

    public static void pushpc(int pc) {
        pcstack.push(pc);
    }

    public static boolean pcstackEmpty() {
        return pcstack.empty();
    }

    public static int poppc() {
        set(SP, stack.size());
        return pcstack.pop();
    }

    public static double push(double pc) {
        set(SP, stack.size());
        stack.push(pc);
        return pc;
    }

    public static boolean empty() {
        return stack.empty();
    }

    public static double pop() {
        if (empty()) throw new RuntimeException("empty stack");
        set(SP, stack.size());
        return stack.pop();
    }

    public static void addIncluded(String include) {
        includes.add(include);
    }

    public static boolean isIncluded(String include) {
        return includes.contains(include);
    }

    public static boolean isValidIdentifier(String name) {
        return name.matches("[a-zA-Z~^_][a-zA-Z0-9~^_]*");
    }

    public static boolean invalidLabelName(String name) {
        return !name.startsWith(":") || !isValidIdentifier(name.substring(1));
    }

    public static boolean isDefinedLabelName(String name) {
        return labels.containsKey(name);
    }

    public static boolean isDeclaredIdentifier(String name) {
        if (name.startsWith("@")) name = name.toUpperCase();
        return identifiers.containsKey(name);
    }

    public static boolean isValidVariableName(String name) {
        return isValidIdentifier(name) && !identifiers.containsKey(name);
    }

    public static double fix3(double x) {
        return Math.round(x * 1000) / 1000D;
    }

    public static double bool(boolean x) {
        return x ? 1 : 0;
    }

    public static double parseMemAddr(String token) {
        if(isValidMemoryAddress(token)) return parseMemAddr(token.substring(1, token.length() - 1));
        else return parse(token);
    }

    public static boolean isValidMemoryAddress(String token) {

        return token.startsWith("[") && token.endsWith("]");
    }

    public static double parse(final String token) {
        return parse(token, true);
    }

    public static double parse(final String token, boolean identifier) {
        if (identifier && isDeclaredIdentifier(token)) return get(token);
        if (token.startsWith("'") && token.endsWith("'")) return unescape(token.substring(1, token.length() - 1)).charAt(0);
        if (token.startsWith("#")) return Integer.parseInt(token.substring(1), 16);
        if (token.startsWith("%")) return Integer.parseInt(token.substring(1), 2);
        if (token.startsWith("0X")) return Integer.parseInt(token.substring(2), 16);
        if (token.startsWith("0B")) return Integer.parseInt(token.substring(2), 2);
        return Double.parseDouble(token);
    }

    public static String unescape(String str) {
        StringBuilder result = new StringBuilder();
        boolean escaping = false;

        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);

            if (escaping) {
                switch (ch) {
                    case 'n':
                        result.append('\n');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 't':
                        result.append('\t');
                        break;
                    case 'b':
                        result.append('\b');
                        break;
                    case 'f':
                        result.append('\f');
                        break;
                    case '\\':
                        result.append('\\');
                        break;
                    case '\'':
                        result.append('\'');
                        break;
                    case '\"':
                        result.append('\"');
                        break;
                    case 's':
                        result.append(' ');
                        break;
                    case '0':
                        result.append('\0');
                        break;
                    default:
                        result.append('\\').append(ch);
                        break;
                }
                escaping = false;
            } else if (ch == '\\') {
                escaping = true;
            } else {
                result.append(ch);
            }
        }
        if (escaping) {
            result.append('\\');
        }

        return result.toString();
    }

    public static boolean isComment(String command, String token) {
        return command.startsWith(";") || token.equals("REM");
    }
}
