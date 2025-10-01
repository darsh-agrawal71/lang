package cmd;

import java.util.function.Consumer;

import static cmd.Globals.*;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.Arrays;


public enum StringCommand {
    ASCIZ(str -> {
        str = unescape(stripQuotes(str)) + "\0";
        double ptr = Memory.malloc(str.length());
        if (Double.isNaN(ptr)) throw new RuntimeException("malloc failed. insufficient mem.");
        for (int i = (int) ptr, j = 0; j < str.length(); i++, j++) {
            Memory.set(i, str.charAt(j));
        }
        pushHistory(ptr);
    }),
    ASCII(str -> {
        str = unescape(stripQuotes(str));
        double ptr = Memory.malloc(str.length());
        if (Double.isNaN(ptr)) throw new RuntimeException("malloc failed. insufficient mem.");
        for (int i = (int) ptr, j = 0; j < str.length(); i++, j++) {
            Memory.set(i, str.charAt(j));
        }
        pushHistory(ptr);
    });

    private static final HashSet<String> strvalues = Arrays.stream(values()).map(StringCommand::name).collect(Collectors.toCollection(HashSet<String>::new));

    private final Consumer<String> executable;

    StringCommand(Consumer<String> executable) {
        this.executable = executable;
    }

    public static HashSet<String> getStrValues() {
        return strvalues;
    }

    public void execute(String str) { executable.accept(str); }
}
