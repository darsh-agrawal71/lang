package cmd;

import java.util.*;
import java.util.function.*;

public class Globals {
    public static final double NULL = Double.NaN;
    public static ArrayList<String> lines;

    public static final String
            $ = "$",
            $$ = "$$",
            $$$ = "$$$",
            PI = "@PI",
            E = "@E",
            SP = "@SP",
            X = "@X",
            Y = "@Y",
            Z = "@Z",
            NAN = "@NAN",
            INF = "@INF";
    private static final HashMap<String, Double> identifiers = new HashMap<>();
    private static final HashMap<String, Integer> labels = new HashMap<>();
    private static final Stack<Integer> pcstack = new Stack<>();
    private static final Stack<Double> stack = new Stack<>();
    private static final ArrayList<String> consts = new ArrayList<>();
    private static final ArrayList<String> includes = new ArrayList<>();
    private static final ArrayList<FileHandle> fileHandles = new ArrayList<>();
    public static int PC = 0;

    static HashMap<String, Integer> getLabels() { return (HashMap<String, Integer>) labels.clone(); }
    static HashMap<String, Double> getIdentifiers() {return (HashMap<String, Double>) identifiers.clone(); }

    public static void init() {
        fileHandles.add(FileHandle.STDIO);
        Memory.MEMORY[Memory.RAM_SIZE] = FileHandle.STDIO.high(); // ROM[0]
        Memory.MEMORY[Memory.RAM_SIZE + 1] = FileHandle.STDIO.low(); // ROM[1]
        declunsafe($, 0, false);
        declunsafe($$, 0, false);
        declunsafe($$$, 0, false);
        declunsafe(X, 0, false);
        declunsafe(Y, 0, false);
        declunsafe(Z, 0, false);
        declunsafe(SP, 0, false);
        declunsafe(PI, Math.PI, true);
        declunsafe(E, Math.E, true);
        declunsafe(NAN, Double.NaN, true);
        declunsafe(INF, Double.POSITIVE_INFINITY, true);
        for (int i = 0; i < 32; i++) declunsafe("@R" + i, 0, false);
        for (int i = 0; i < Memory.RAM_SIZE; i++) Memory.set(i, NULL);
    }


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
        if (!Validate.isDeclaredIdentifier(name)) return;
        if (name.startsWith("@")) name = name.toUpperCase();

        if (!consts.contains(name)) identifiers.put(name, value);
    }

    public static void deflbl(String name) {
        deflbl(name, PC);
    }

    public static void deflbl(String name, int PC) {
        if (Validate.isDefinedLabelName(name)) return;
        if (Validate.invalidLabelName(name)) return;
        labels.put(name, PC);
    }

    public static int getlbl(String name) {
        return labels.get(name);
    }

    public static void declconst(String name, double value) {
        decl(name, value, true);
    }

    public static void declvar(String name, double value) {
        decl(name, value, false);
    }

    public static void declunsafe(String name, double value, boolean constant) {
        if (constant) consts.add(name);
        identifiers.put(name, value);
    }

    private static void decl(String name, double value, boolean constant) {
        if (!Validate.isValidVariableName(name)) return;
        if (constant) consts.add(name);
        identifiers.put(name, value);
    }

    public static String stripQuotes(String str) {
        return str.substring(1, str.length() -1);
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

    public static String processString(double psz) {
        StringBuilder start = new StringBuilder();
        int i = 0; char j;
        while ((j = (char) Memory.get(psz + i++)) != 0) start.append(j);
        return start.toString();
    }

    public static FileHandle getFile(double H, double L) {
        return fileHandles.stream().filter(f -> f.high() == H && f.low() == L).findFirst().get();
    }

    public static FileHandle fopen(String file) {
        FileHandle hF = new FileHandle(file);
        fileHandles.add(hF);
        return hF;
    }

    public static void fclose(FileHandle hF) {
        fileHandles.remove(hF);
        hF.free();
    }

    public static double fix3(double x) {
        return Math.round(x * 1000) / 1000D;
    }

    public static void unsafe(UnsafeRunnable run) {
        try { run.run(); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    public static DoubleUnaryOperator v2d(DoubleConsumer func) {
        return operand -> {
            func.accept(operand);
            return 0;
        };
    }

    public static double frombool(boolean x) {
        return x ? 1 : 0;
    }

    public static boolean tobool(double x) {
        return x != 0;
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

    public static <T> int firstIndexOfThatMatches(T[] arr, Predicate<T> predicate) {
        for (int i = 0; i < arr.length; i++) {
            T el = arr[i];
            if (predicate.test(el)) return i;
        }
        return -1;
    }
}
