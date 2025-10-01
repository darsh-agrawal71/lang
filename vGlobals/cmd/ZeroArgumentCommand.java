package cmd;

import static cmd.Globals.*;

public enum ZeroArgumentCommand {
    RSR(() -> {
        if (!pcstackEmpty()) PC = poppc();
    }),
    EXIT(() -> Exit.withCode(0)),
    EMP(() -> pushHistory(frombool(empty()))),
    PUSH(() -> push($())),
    POP(() -> pushHistory(pop()));

    private final Runnable runnable;

    ZeroArgumentCommand(Runnable runnable) {
        this.runnable = runnable;
    }

    public void executable() {
        runnable.run();
    }
}
