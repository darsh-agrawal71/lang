package cmd;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static cmd.Globals.frombool;

public enum TwoArgumentCommand {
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
    EQ((a, b) -> frombool(a == b)),
    NEQ((a, b) -> frombool(a != b)),
    GT((a, b) -> frombool(a > b)),
    LT((a, b) -> frombool(a < b)),
    GTE((a, b) -> frombool(a >= b)),
    LTE((a, b) ->  frombool(a <= b)),
    AND((a, b) -> frombool(a != 0 && b != 0)),
    OR((a, b) -> frombool(a != 0 || b != 0)),
    EOR(NEQ.executable),
    MAX(Double::max),
    ANB((a, b) -> (long)a & (long)b),
    ORB((a, b) -> (long)a | (long) b),
    XRB((a, b) -> (long) a ^ (long) b),
    SHL((a, b) -> (long) a << (long) b),
    SHR((a, b) -> (long) a >> (long) b);

    public static final List<String> noHistoryCommands = List.of("SYSCALL");

    private final DoubleBinaryOperator executable;
    TwoArgumentCommand(DoubleBinaryOperator executable) {
        this.executable = executable;
    }


    public double execute(double a, double b) {
        return executable.applyAsDouble(a, b);
    }
}
