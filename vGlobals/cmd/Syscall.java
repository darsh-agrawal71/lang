package cmd;

import java.util.function.BiConsumer;

import static cmd.Globals.*;

public enum Syscall {
    IN((__, ___) -> pushHistory(Parser.parse(FileHandle.STDIO.in().next(), false, false))),
    GETS((start, len) -> {
        String in = FileHandle.STDIO.in().nextLine();
        in = in.length() > len - 1 ? in.substring(0, len.intValue() - 1) : in;
        in += "\0";
        for (int i = 0; i < in.length(); i++) {
            Memory.set(start + i, in.charAt(i));
        }
    }),
    PUTC((arg1, __) -> System.out.print((char) arg1.intValue())),
    PUTS((start, __) -> {
        int i = 0;
        char j;
        System.out.print(processString(start));
    }),
    PUTD((arg1, __) -> System.out.print(arg1)),
    RANDOM((__, ___) -> pushHistory(Math.random())),
    RNG((arg1, arg2) -> pushHistory((int) (Math.random() * (arg2 - arg1 + 1)) + arg1)),
    TIME((__, ___) -> {
        java.time.Instant now = java.time.Instant.now();
        double us = now.toEpochMilli() * 1000D + now.getNano() / 1000D;
        push(us);
    }),
    STRCPY((src, dest) -> {
        for (int i = 0; Memory.get(src + i) != '\0'; i++) {
            Memory.set(dest + i, Memory.get(src + i));
        }
    }),
    LEN((heap, __) -> {
        int i = 0;
        while (Memory.get(heap + i) != 0) i++;
        pushHistory(i);
    }),
    SLEEP((ms, __) -> {
        try {
            Thread.sleep(ms.intValue());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }),
    MALLOC((len, __) -> pushHistory(Memory.malloc(len))),
    FREE((startIndex, len) -> {
        for (int i = startIndex.intValue(); i < startIndex + len; i++) Memory.set(i, NULL);
    }),
    FOPEN((pszFileName, ___) -> {
        FileHandle handle = fopen(processString(pszFileName));
        double addr = Memory.malloc(2);
        Memory.set(addr, handle.high());
        Memory.set(addr + 1, handle.low());
        pushHistory(addr);
    }),
    FGETS((phFile, dbBufLen) -> {
        final int nBufLen = dbBufLen.intValue() - 1; // inclusive of null terminator
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        final String rawln = hF.in().nextLine();
        final String ln = rawln.length() > nBufLen ? rawln.substring(0, nBufLen) : rawln;
        final double ptr = Memory.malloc(ln.length());
        if (Double.isNaN(ptr)) throw new RuntimeException("malloc failed. insufficient mem.");
        for (int i = (int) ptr, j = 0; j < ln.length(); i++, j++) {
            Memory.set(i, ln.charAt(j));
        }
        pushHistory(ptr);
    }),
    FIN((phFile, __) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        pushHistory(Parser.parse(hF.in().next(), false, false));
    }),
    FPUTS((phFile, pszMsg) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        hF.out().print(processString(pszMsg));
    }),
    FPUTD((phFile, db) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        hF.out().print(db);
    }),
    FPUTC((phFile, ch) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        hF.out().print((char) ch.intValue());
    }),
    FPUTINT((phFile, n) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        hF.out().print(n.intValue());
    }),
    FPUTINTF((phFile, n) -> {
        final int radix = (int) pop();
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        hF.out().print(Integer.toString(n.intValue(), radix));
    }),
    FCLOSE((phFile, __) -> {
        final FileHandle hF = getFile(Memory.get(phFile), Memory.get(phFile + 1));
        fclose(hF);
        Memory.set(phFile, NULL);
        Memory.set(phFile + 1, NULL);
    }),
    FFLUSH((phFile, __) -> getFile(
            Memory.get(phFile),
            Memory.get(phFile + 1))
            .out()
            .flush()),
    GETC((__, ____) -> pushHistory(FileHandle.STDIO.in().next().charAt(0))),
    FGETC((phFile, ___) -> pushHistory(
            getFile(
                    Memory.get(phFile),
                    Memory.get(phFile + 1)
            )
                    .in()
                    .next()
                    .charAt(0)
    )),
    PUTINT((n, __) -> FileHandle.STDIO.out().print(n.intValue())),
    PUTINTF((n, radix) -> FileHandle.STDIO.out().print(Integer.toString(n.intValue(), radix.intValue())));


    private static final Syscall[] values = values();
    private final BiConsumer<Double, Double> executable;

    Syscall(BiConsumer<Double, Double> executable) {
        this.executable = executable;
    }

    public static void dispatch(double arg2, double arg1, double syscode) {
        values[(int) syscode].executable.accept(arg1, arg2);
    }
}
