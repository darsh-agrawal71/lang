package cmd;

import static cmd.Globals.*;

public enum ZeroArgumentCommand implements ZeroArgumentCommandExecutable {
    RSR(() -> {
        if (!pcstackEmpty()) PC = poppc();
    }),
    EXIT(() -> System.exit(0)),
    EMP(() -> pushHistory(bool(empty()))),
    PUSH(() -> push($())),
    POP(() -> pushHistory(pop()));

    private final ZeroArgumentCommandExecutable executable;

    ZeroArgumentCommand(ZeroArgumentCommandExecutable executable) {
        this.executable = executable;
    }


    @Override
    public void execute() {
        executable.execute();
    }
}
