import cmd.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;

import static cmd.Globals.*;

public class Main {

    public static final String MAIN = ":main";

    public static void main(String[] args) throws IOException {
        lines = new ArrayList<>(Files.readAllLines(Path.of(args[0])));
        Globals.init();
        lines = Preprocessor.process(lines);
        lines = initLabels(lines);
        if (!Validate.isDefinedLabelName(MAIN)) throw new RuntimeException("missing main subroutine");
        else for (PC = getlbl(MAIN); PC < lines.size(); PC++) {
            final String command = lines.get(PC).stripLeading();
            if (command.isBlank() || command.isEmpty()) continue;
            final String[] tokens = Tokenizer.makeTokens(command);
            if (!Validate.isComment(command)) try {
                Parser.parseCommand(command, tokens);
            } catch (Exception e) {
                Exit.TASKS.add(() -> {
                    throw new RuntimeException(e.getMessage() + "\nCommand: " + command, e);
                });
            }
        }
        Exit.withCode(0);
    }

    private static ArrayList<String> initLabels(ArrayList<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).stripLeading();
            if (line.isBlank() || line.isEmpty()) continue;
            String[] tokens = Tokenizer.makeTokens(line);
            if (tokens[0].startsWith(":")) {
                deflbl(tokens[0], i);
                lines.set(i, "LBL " + tokens[0]);
            }
            tokens[0] = tokens[0].toUpperCase();
            if (tokens.length == 2 && !Validate.isComment(line) && Objects.equals(tokens[0], "LBL")) {
                deflbl(tokens[1], i);
            }
        }
        return lines;
    }

}
