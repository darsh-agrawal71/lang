package cmd;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public class Preprocessor {
    private static final HashMap<String, String> macros = new HashMap<>();
    public static ArrayList<String> process(ArrayList<String> lines) {
        lines = lines.stream()
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(ArrayList::new));
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.startsWith("!include")) {
                String[] tokens = Tokenizer.makeTokens(line);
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
                    ArrayList<String> include = process(
                            new ArrayList<>(Files.readAllLines(pfile))
                    );
                    lines.remove(i);
                    lines.addAll(i, include);
                    i += include.size() - 1;
                } catch (IOException e) {
                    throw new RuntimeException("Failed to include file: " + pfile, e);
                }

                addIncluded(pfile.toString());
                continue;
            }
            String[] tokens = Tokenizer.makeTokens(line);
            if (tokens[0].equals("!define")) {
                if (!Validate.isValidIdentifier(tokens[1])) throw new RuntimeException("invalid macro identifier " + tokens[1]);
                if (!macros.containsKey(tokens[2]) && !Validate.isValidString(tokens[2])) throw new RuntimeException("invalid macro contents " + tokens[2]);
                if (macros.containsKey(tokens[1])) throw new RuntimeException("tried double defining macro " + tokens[1]);

                macros.put(tokens[1], !macros.containsKey(tokens[2]) ? stripQuotes(tokens[2]) : macros.get(tokens[2]));

                lines.remove(i);
                i--;
                continue;
            }
            if (tokens[0].equals("!undef")) macros.remove(tokens[1]);
            tokens[0] = tokens[0].toUpperCase();
            if (tokens[0].equals(VariableCommand.DECL.name()) && tokens.length == 2) {
                VariableCommand.valueOf(tokens[0]).execute(tokens[1]);
                lines.remove(i);
                i--;
            } else if ((tokens[0].equals(VariableValueCommand.DECL.name()) || tokens[0].equals(VariableValueCommand.CONST.name())) && tokens.length == 3) {
                VariableValueCommand.valueOf(tokens[0]).execute(tokens[1], Parser.parse(tokens[2]));
                lines.remove(i);
                i--;
            }
        }
        lines = lines.stream().map(line -> {
            String out = line;
            String prev = "";
            for (int i = 0; i < 128 && !prev.equals(out); i++)
                for (Map.Entry<String, String> entry : macros.entrySet()) {
                    String macro = entry.getKey();
                    String value = unescape(entry.getValue());
                    prev = out;
                    out = replaceMacros(out, macro, value);
                }
            return out;
        }).collect(Collectors.toCollection(ArrayList::new));
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.contains("\n")) {
                String[] sublines = line.split("\n");
                lines.remove(i);
                lines.addAll(i, List.of(sublines));
            }
        }
        return lines;
    }

    public static String replaceMacros(String line, String macro, String value) {

        String[] sublines = line.split("\n");
        for (int k = 0; k < sublines.length; k++) {
            String[] tokens = Tokenizer.makeTokens(sublines[k]);
            for (int i = 0; i < tokens.length; ++i) {
                String token = tokens[i];
                if (Validate.isValidString(token) || Validate.isValidCharacterLiteral(token)) continue;
                if (token.equals(macro))
                    tokens[i] = value;
            }
            sublines[k] = String.join(" ", tokens);
        }
        return String.join("\n", sublines);
    }
}
