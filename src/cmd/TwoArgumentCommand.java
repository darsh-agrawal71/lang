package cmd;

import java.util.List;

import static cmd.Globals.bool;

public enum TwoArgumentCommand implements TwoArgumentCommandExecutable {
    ADD(Double::sum),
    SUB((a, b) -> a - b),
    MUL((a, b) -> a * b),
    DIV((a, b) -> b == 0 ? 1/0 : a / b),
    MOD((a, b) -> b == 0 ? 1/0 : a % b),
    EXP(Math::pow),
    E((a, b) -> a * Math.pow(10, b)),
    NRT((a, b) -> Math.pow(a, 1/b)),
    FDIV((a, b) -> b == 0 ? 1/0 : Math.floor(a/b)),
    MIN(Double::min),
    EQ((a, b) -> bool(a == b)),
    NEQ((a, b) -> bool(a != b)),
    GT((a, b) -> bool(a > b)),
    LT((a, b) -> bool(a < b)),
    GTE((a, b) -> bool(a >= b)),
    LTE((a, b) ->  bool(a <= b)),
    AND((a, b) -> bool(a != 0 && b != 0)),
    OR((a, b) -> bool(a != 0 || b != 0)),
    EOR(NEQ.executable),
    MAX(Double::max);

    public static final List<String> noHistoryCommands = List.of("SYSCALL");

    private final TwoArgumentCommandExecutable executable;
    TwoArgumentCommand(TwoArgumentCommandExecutable executable) {
        this.executable = executable;
    }


    @Override public double execute(double a, double b) {
        return executable.execute(a, b);
    }
}
