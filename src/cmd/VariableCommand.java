package cmd;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static cmd.Globals.*;

public enum VariableCommand implements VariableCommandExecutable {
    INC(identifier -> set(identifier, get(identifier) + 1)),
    DEC(identifier -> set(identifier, get(identifier) - 1)),
    DECL(identifier -> VariableValueCommand.DECL.execute(identifier, 0)),
    LBL(Globals::deflbl),
    JMP(identifier -> PC = getlbl(identifier)),
    JNZ(identifier -> {
        if ($() != 0) PC = getlbl(identifier);
    }),
    JZ(identifier -> {
        if ($() == 0) PC = getlbl(identifier);
    }),
    JSR(identifier -> {
        pushpc(PC);
        JMP.executable.execute(identifier);
    }),
    PUSH(identifier -> push(get(identifier))),
    POP(identifier -> VariableValueCommand.MOV.execute(identifier, pushHistory(pop())));
    private static final List<String> strValues = Arrays.stream(values()).map(VariableCommand::name).collect(Collectors.toList());

    private final VariableCommandExecutable executable;

    VariableCommand(VariableCommandExecutable executable) {
        this.executable = executable;
    }


    @Override
    public void execute(String identifier) {
        executable.execute(identifier);
    }

    public static List<String> getStrValues() {
        return strValues;
    }
}
