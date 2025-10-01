package cmd;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tokenizer {
    private static final Pattern PATTERN_SPLIT = Pattern.compile("'(?:\\\\.|[^'\\\\])*'|\"(?:\\\\.|[^\"\\\\])*\"|\\S+");
    public static String[] makeTokens(String command) {
        final ArrayList<String> traw = new ArrayList<>();
        final Matcher matcher = PATTERN_SPLIT.matcher(command);
        while (matcher.find()) {
            traw.add(matcher.group());
        }
        return traw.toArray(String[]::new);
    }
}
