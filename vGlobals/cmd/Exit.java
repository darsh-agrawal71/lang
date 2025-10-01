package cmd;

import java.util.ArrayList;
import java.util.Arrays;

import static cmd.Globals.*;

public class Exit {
    public static final ArrayList<Runnable> TASKS = new ArrayList<>();
    public static Runnable MEMDUMP(int len) {
        return () -> System.out.println(Arrays.toString(Arrays.stream(Memory.MEMORY).limit(len).toArray()));
    }

    public static final Runnable PRINT_GPREG_FILE = () -> {
        for (int i = 0; i < 32; i++) System.out.println("@R" + i + " = " + get("@R" + i));
    };

    public static final Runnable PRINT_HIST_STACK = () -> {
        System.out.println("$ = " + get($));
        System.out.println("$$ = " + get($$));
        System.out.println("$$$ = " + get($$$));
    };

    public static final Runnable PRINT_SCRATCH_REGS = () -> {
        System.out.println("X = " + get(X));
        System.out.println("Y = " + get(Y));
        System.out.println("Z = " + get(Z));
    };

    public static final Runnable PRINT_STACK = () -> {
        System.out.println("@SP = " + get(SP));
        while (!empty()) {
            System.out.println(pop());
        }
    };

    public static void withCode(int code) {
        TASKS.forEach(Runnable::run);
        System.exit(code);
    }
}
