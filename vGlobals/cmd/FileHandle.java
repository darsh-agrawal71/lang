package cmd;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.UUID;

import static cmd.Globals.*;

public class FileHandle {
    private static final UUID hSTDIO = UUID.fromString("00000000-0000-0000-0000-00000000000");
    private final String filePath;
    private long H;
    private long L;
    private Scanner in = null;
    private PrintStream out = null;

    public static final FileHandle STDIO = new FileHandle(hSTDIO.getMostSignificantBits(), hSTDIO.getLeastSignificantBits(), new Scanner(System.in), System.out);
    private FileHandle(long H, long L, Scanner in, PrintStream out) {
        this.H = H;
        this.L = L;
        this.in = in;
        this.out = out;
        filePath = "";
    }

    public FileHandle(String filePath) {
        this(filePath, UUID.randomUUID());
    }

    public FileHandle(String filePath, UUID uuid) {
        this.filePath = filePath;
        H = uuid.getMostSignificantBits();
        L = uuid.getLeastSignificantBits();
        File file = new File(filePath());
        unsafe(() -> out = new PrintStream(new FileOutputStream(file, true)));
        unsafe(() -> in = new Scanner(file));
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof FileHandle)) return false;
        final FileHandle fileHandle = (FileHandle) obj;
        return fileHandle.high() == high()
            && fileHandle.low() == low()
            && fileHandle.filePath().equals(filePath());
    }

    public String filePath() {
        return filePath;
    }

    public long high() {
        return H;
    }

    public long low() {
        return L;
    }
    public Scanner in() {
        return in;
    }

    public PrintStream out() {
        return out;
    }

    public void free() {
        out.flush();
        out.close();
        in.close();
    }
}
