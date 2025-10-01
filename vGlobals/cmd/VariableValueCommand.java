package cmd;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public enum VariableValueCommand {
    MOV(Globals::set),
    DECL(Globals::declvar),
    CONST(Globals::declconst),
    SET(MOV.executable),
    LD(MOV.executable),
    JNZ((identifier, value) -> {
        if (value != 0) VariableCommand.JMP.execute(identifier);
    }),
    JZ((identifier, value) -> {
        if (value == 0) VariableCommand.JMP.execute(identifier);
    });

    private static final List<String> strValues = Arrays.stream(values()).map(VariableValueCommand::name).collect(Collectors.toList());

    private final BiConsumer<String, Double> executable;

    VariableValueCommand(BiConsumer<String, Double> executable) {
        this.executable = executable;
    }

    public void execute(String identifier, double value) {
        executable.accept(identifier, value);
    }

    public static List<String> getStrValues() {
        return strValues;
    }
}
