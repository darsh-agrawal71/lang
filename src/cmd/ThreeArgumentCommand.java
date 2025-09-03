package cmd;

import java.util.List;

public enum ThreeArgumentCommand implements ThreeArgumentCommandExecutable {
    SYSCALL((code, arg1, arg2) -> { Syscall.dispatch(arg2, arg1, code); return 0; });

    public static final List<String> noHistoryCommands = List.of("SYSCALL");
    private final ThreeArgumentCommandExecutable executable;

    ThreeArgumentCommand(ThreeArgumentCommandExecutable executable) {
        this.executable = executable;
    }

    @Override
    public double execute(double a, double b, double c) {
        return executable.execute(a, b, c);
    }
}
