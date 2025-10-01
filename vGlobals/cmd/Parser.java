package cmd;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static cmd.Globals.firstIndexOfThatMatches;
import static cmd.Globals.pushHistory;

public class Parser {
    public static double parseMemAddr(String token) {
        if(Validate.isValidMemoryAddress(token)) return parseMemAddr(token.substring(1, token.length() - 1));
        else return parse(token);
    }

    public static double parse(final String token) {
        return parse(token, true, true);
    }

    public static double parse(String token, boolean identifier, boolean chLiteral) {
        if (identifier && Validate.isDeclaredIdentifier(token)) return Globals.get(token);
        if (chLiteral&& Validate.isValidCharacterLiteral(token)) return Globals.unescape(Globals.stripQuotes(token)).charAt(0);
        if (token.startsWith("#")) return Integer.parseInt(token.substring(1), 16);
        if (token.startsWith("%")) return Integer.parseInt(token.substring(1), 2);
        token = token.toUpperCase();
        if (token.startsWith("0X")) return Integer.parseInt(token.substring(2), 16);
        if (token.startsWith("0B")) return Integer.parseInt(token.substring(2), 2);
        double $ = Double.parseDouble(token);
        if (Double.isNaN($) || Double.isInfinite($)) throw new RuntimeException("Invalid literal");
        else return $;
    }

    public static void parseCommand(String command, String[] t) {
        double p1, p2, x;
        final String[] tokens;
        Stream<String> ts = Arrays.stream(t);
        if (ts.anyMatch(Validate::isComment)) {
            List<String> tl = Arrays.asList(t);
            tokens = Arrays.stream(t, 0, firstIndexOfThatMatches(t, Validate::isComment)).toArray(String[]::new);
        } else tokens = t;
        tokens[0] = tokens[0].toUpperCase();
        switch (tokens.length) {
            case 1:
                ZeroArgumentCommand.valueOf(tokens[0]).executable();
                break;
            case 2:
                try {
                    if (Validate.isValidString(tokens[1]) && StringCommand.getStrValues().contains(tokens[0])) {
                        StringCommand.valueOf(tokens[0]).execute(tokens[1]);
                        return;
                    }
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
                    if (Validate.isValidString(tokens[1]) && StringValueCommand.getStrValues().contains(tokens[0])) {
                        StringValueCommand.valueOf(tokens[0]).execute(tokens[1], parse(tokens[2]));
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
                        boolean isp1addr = Validate.isValidMemoryAddress(tokens[1]);
                        boolean isp2addr = Validate.isValidMemoryAddress(tokens[2]);
                        double a2 = isp2addr ? Memory.get(parseMemAddr(tokens[2])) : parse(tokens[2]);
                        if (isp1addr) Memory.set(parseMemAddr(tokens[1]), a2);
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
