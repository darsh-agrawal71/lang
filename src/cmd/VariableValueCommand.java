package cmd;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public enum VariableValueCommand implements VariableValueCommandExecutable {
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

    private final VariableValueCommandExecutable executable;

    VariableValueCommand(VariableValueCommandExecutable executable) {
        this.executable = executable;
    }


    @Override
    public void execute(String identifier, double value) {
        executable.execute(identifier, value);
    }

    public static List<String> getStrValues() {
        return strValues;
    }
}
