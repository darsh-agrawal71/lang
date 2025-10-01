package cmd;

import java.util.Arrays;
import java.util.HashSet;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public enum StringValueCommand {
    ASCIZ((str, start) -> {
        str = unescape(stripQuotes(str)) + "\0";
        for (int i = start.intValue(), j = 0; j < str.length(); i++, j++) {
            Memory.set(i, str.charAt(j));
        }
    }),
    ASCII((str, start) -> {
        str = unescape(stripQuotes(str));
        for (int i = start.intValue(), j = 0; j < str.length(); i++, j++) {
            Memory.set(i, str.charAt(j));
        }
    });

    private final BiConsumer<String, Double> executable;
    private static final HashSet<String> strvalues = Arrays.stream(values()).map(StringValueCommand::name).collect(Collectors.toCollection(HashSet<String>::new));
    StringValueCommand(BiConsumer<String, Double> executable) {
        this.executable = executable;
    }

    public void execute(String str, Double value) {
        executable.accept(str, value);
    }

    public static HashSet<String> getStrValues() {
        return strvalues;
    }
}
