package cmd;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

import static cmd.Globals.*;

public enum OneArgumentCommand {
    SQRT(fix3(Math::sqrt)),
    CBRT(fix3(Math::cbrt)),
    SQ(x -> x * x),
    CB(x -> x * x * x),
    ABS(x -> x < 0 ? -x : x),
    CEIL(Math::ceil),
    RND(Math::round),
    FLR(Math::floor),
    SGN(x -> x > 0 ? 1 : (x < 0 ? -1 : 0)),
    FAC(x -> {
        int y = (int) Math.floor(x);
        int f = 1;
        for (; y > 0; --y) f *= y;
        return f;
    }),
    REC(x -> x == 0 ? 1/0 : 1/x),
    SIN(fix3(Math::sin)),
    COS(fix3(Math::cos)),
    TAN(fix3(Math::tan)),
    LN(fix3(Math::log)),
    LOG10(fix3(Math::log10)),
    LOG2(fix3(x -> Math.log(x) / Math.log(2))),
    RAD(fix3(Math::toRadians)),
    DEG(fix3(Math::toDegrees)),
    NOT(a -> frombool(a == 0)),
    RAM(Memory::get),
    PUSH(Globals::push),
    EXIT(v2d(code -> Exit.withCode((int) code))),
    ISNAN(x -> frombool(Double.isNaN(x))),
    ISINF(x -> frombool(Double.isInfinite(x))),
    NTB(x -> ~(long) x);


    private final DoubleUnaryOperator executable;
    public static final List<String> noHistoryCommands = List.of("PUSH", "SYSCALL", "EXIT");
    OneArgumentCommand(DoubleUnaryOperator executable) {
        this.executable = executable;
    }


    public double execute(double x) {
        return executable.applyAsDouble(x);
    }

    private static DoubleUnaryOperator fix3(DoubleUnaryOperator old) {
        return x -> Globals.fix3(old.applyAsDouble(x));
    }
}
