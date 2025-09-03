package cmd;

import static cmd.Globals.*;

public enum Syscall implements SyscallExecutable {
    IN((__, ___) -> pushHistory(parse(STDIN.next(), false))),
    GETS((start, len) -> {
        String in = STDIN.nextLine();
        in = in.length() > len-1? in.substring(0, (int) len-1) : in;
        in += "\0";
        for (int i = 0; i < in.length(); i++) {
            setmemaddr(start + i, in.charAt(i));
        }
    }),
    PUTCHAR((arg1, __) -> System.out.print((char) arg1)),
    PUTS((start, __) -> {
        int i = 0;
        char j;
        while ((j = (char) getmemaddr(start + i++)) != 0) System.out.print(j);
    }),
    PUTD((arg1, __) -> System.out.print(arg1)),
    RANDOM((__, ___) -> pushHistory(Math.random())),
    RNG((arg1, arg2) -> pushHistory((int) (Math.random() * (arg2 - arg1 + 1)) + arg1)),
    TIME((__, ___) -> { java.time.Instant now = java.time.Instant.now(); double us = now.toEpochMilli() * 1000D + now.getNano() / 1000D; push(us); }),
    STRCPY((src, dest) -> {
        for (int i = 0; getmemaddr(src + i) != '\0'; i++) {
            setmemaddr(dest + i, getmemaddr(src + i));
        }
    }),
    LEN((heap, __) -> {
        int i = 0;
        while (getmemaddr(heap + i) != 0) i++;
        pushHistory(i);
    }),
    SLEEP((ms, __) -> {
        try {
            Thread.sleep((int)ms);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    });

    private final SyscallExecutable executable;
    private static final Syscall[] values = values();

    Syscall(SyscallExecutable executable) {
        this.executable = executable;
    }

    public static void dispatch(double arg2, double arg1, double syscode) {
        values[(int) syscode].executable.execute(arg1, arg2);
    }


    @Override
    public void execute(double a, double b) {
        executable.execute(a, b);
    }
}
