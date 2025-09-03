import cmd.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public class Main {

    public static final String MAIN = ":main";
    public static final Pattern PATTERN_SPLIT = Pattern.compile("'(?:\\\\.|[^'\\\\])*'|\"(?:\\\\.|[^\"\\\\])*\"|\\S+");

    public static void main(String[] args) throws IOException {
        ArrayList<String> lines = new ArrayList<>(Files.readAllLines(Path.of(args[0])));
        initGlobals();
        lines = preprocess(lines);
        lines = initLabels(lines);
        if (!isDefinedLabelName(MAIN)) throw new RuntimeException("missing main subroutine");
        else for (PC = getlbl(MAIN); PC < lines.size(); PC++) {
            final String command = lines.get(PC).stripLeading();
            if (command.isBlank() || command.isEmpty()) continue;
            final String[] tokens = makeTokens(command);
            if (!isComment(command, tokens[0])) try {
                parseCommand(command, tokens);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage() + "\nLine: " + PC, e);
            }

        }
    }

    private static ArrayList<String> preprocess(ArrayList<String> lines) {
        lines = lines.stream()
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(ArrayList::new));

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("!include")) {
                String[] tokens = makeTokens(line);
                if (tokens.length < 2) {
                    throw new RuntimeException("Invalid include directive: " + line);
                }

                String file = stripQuotes(tokens[1]);
                Path pfile = Path.of(file).toAbsolutePath().normalize();

                if (isIncluded(pfile.toString())) {
                    lines.remove(i);
                    i--;
                    continue;
                }

                try {
                    ArrayList<String> include = preprocess(
                            new ArrayList<>(Files.readAllLines(pfile))
                    );
                    lines.remove(i);
                    lines.addAll(i, include);
                    i += include.size() - 1;
                } catch (IOException e) {
                    throw new RuntimeException("Failed to include file: " + pfile, e);
                }

                addIncluded(pfile.toString());
            }
        }
        return lines;
    }


    private static String[] makeTokens(String command) {
        final ArrayList<String> traw = new ArrayList<>();
        final Matcher matcher = PATTERN_SPLIT.matcher(command);
        while (matcher.find()) {
            traw.add(matcher.group());
        }
        return traw.toArray(String[]::new);
    }

    private static ArrayList<String> initLabels(ArrayList<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).stripLeading();
            if (line.isBlank() || line.isEmpty()) continue;
            String[] tokens = makeTokens(line);
            if (tokens[0].startsWith(":")) {
                deflbl(tokens[0], i);
                lines.set(i, "LBL " + tokens[0]);
            }
            tokens[0] = tokens[0].toUpperCase();
            if (tokens.length == 2 && !isComment(line, tokens[0]) && Objects.equals(tokens[0], "LBL")) {
                deflbl(tokens[1], i);
            }
        }
        return lines;
    }

    private static void initGlobals() {
        declunsafe($, 0, false);
        declunsafe($$, 0, false);
        declunsafe($$$, 0, false);
        declunsafe(X, 0, false);
        declunsafe(Y, 0, false);
        declunsafe(Z, 0, false);
        declunsafe(SP, 0, false);
        declunsafe(PI, Math.PI, true);
        declunsafe(E, Math.E, true);
        for (int i = 0; i < 32; i++) declunsafe("@R" + i, 0, false);
        for (int i = 0; i < RAM_MAX; i++) setmemaddr(i, Double.NaN);
    }

    private static void parseCommand(String command, String[] t) {
        double p1, p2, x;
        final String[] tokens = Arrays.asList(t).contains(";") ? Arrays.copyOfRange(t, 0, Math.max(Arrays.binarySearch(t, "REM"), Arrays.binarySearch(t, ";"))) : t;
        tokens[0] = tokens[0].toUpperCase();
        switch (tokens.length) {
            case 1:
                ZeroArgumentCommand.valueOf(tokens[0]).execute();
                break;
            case 2:
                try {
                    p1 = parse(tokens[1]);
                    x = OneArgumentCommand.valueOf(tokens[0]).execute(p1);
                    if (!OneArgumentCommand.noHistoryCommands.contains(tokens[0])) pushHistory(x);
                } catch (IllegalArgumentException e) {
                    if (VariableCommand.getStrValues().contains(tokens[0])) VariableCommand.valueOf(tokens[0]).execute(tokens[1]);
                    else throw new RuntimeException(e);
                }
                break;
            case 3:
                try {
                    if (isValidString(tokens[1]) && StringCommand.getStrValues().contains(tokens[0])) {
                        StringCommand.valueOf(tokens[0]).execute(tokens[1], parse(tokens[2]));
                        return;
                    }
                    try {
                        p2 = parse(tokens[2]);
                    } catch (Exception e) {
                        p2 = parseMemAddr(tokens[2]);
                    }
                    try {
                        p1 = parse(tokens[1]);
                    } catch (Exception e) {
                        p1 = parseMemAddr(tokens[1]);
                    }
                    x = TwoArgumentCommand.valueOf(tokens[0]).execute(p1, p2);
                    if (!OneArgumentCommand.noHistoryCommands.contains(tokens[0])) pushHistory(x);
                } catch (Exception e) {
                    if (VariableValueCommand.getStrValues().contains(tokens[0])) {
                        boolean isp1addr = isValidMemoryAddress(tokens[1]);
                        boolean isp2addr = isValidMemoryAddress(tokens[2]);
                        double a2 = isp2addr ? getmemaddr(parseMemAddr(tokens[2])) : parse(tokens[2]);
                        if (isp1addr) setmemaddr(parseMemAddr(tokens[1]), a2);
                        else VariableValueCommand.valueOf(tokens[0]).execute(tokens[1], a2);
                    } else throw new RuntimeException(e);
                }
                break;
            case 4:
                x = ThreeArgumentCommand.valueOf(tokens[0]).execute(parse(tokens[1]), parse(tokens[2]), parse(tokens[3]));
                if (!ThreeArgumentCommand.noHistoryCommands.contains(tokens[0])) pushHistory(x);
                break;
            default:
                throw new RuntimeException("Invalid command " + command);
        }
    }
}
