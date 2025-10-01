package cmd;

import java.util.List;

public enum ThreeArgumentCommand {

    SYSCALL((code, arg1, arg2) -> { Syscall.dispatch(arg2, arg1, code); return 0; });

    public static final List<String> noHistoryCommands = List.of("SYSCALL");
    private final DoubleTernaryOperator executable;

    ThreeArgumentCommand(DoubleTernaryOperator executable) {
        this.executable = executable;
    }
    public double execute(double a, double b, double c) {
        return executable.applyAsDouble(a, b, c);
    }
}
