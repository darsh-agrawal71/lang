package cmd;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cmd.Globals.*;
public enum OneArgumentCommand implements OneArgumentCommandExecutable {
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
    NOT(a -> bool(a == 0)),
    RAM(Globals::getmemaddr),
    PUSH(Globals::push),
    EXIT(code -> { System.exit((int)code); return 42; });


    private final OneArgumentCommandExecutable executable;
    public static final List<String> noHistoryCommands = List.of("PUSH", "SYSCALL", "EXIT");
    OneArgumentCommand(OneArgumentCommandExecutable executable) {
        this.executable = executable;
    }


    @Override
    public double execute(double x) {
        return executable.execute(x);
    }

    private static OneArgumentCommandExecutable fix3(OneArgumentCommandExecutable old) {
        return x -> Globals.fix3(old.execute(x));
    }
}
