package cmd;

import java.util.Arrays;
import java.util.HashSet;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public enum StringCommand implements StringCommandExecutable {
    ASCIZ((str, start) -> {
        str = unescape(stripQuotes(str)) + "\0";
        for (int i = (int) start, j = 0; j < str.length(); i++, j++) {
            setmemaddr(i, str.charAt(j));
        }
    }),
    ASCII((str, start) -> {
        str = unescape(stripQuotes(str));
        for (int i = (int) start, j = 0; j < str.length(); i++, j++) {
            setmemaddr(i, str.charAt(j));
        }
    });

    private final StringCommandExecutable executable;
    private static final HashSet<String> strvalues = Arrays.stream(values()).map(StringCommand::name).collect(Collectors.toCollection(HashSet<String>::new));
    StringCommand(StringCommandExecutable executable) {
        this.executable = executable;
    }

    @Override
    public void execute(String str, double value) {
        executable.execute(str, value);
    }

    public static HashSet<String> getStrValues() {
        return strvalues;
    }
}
