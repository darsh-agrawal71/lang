package cmd;

public class Memory {
    public static final int RAM_SIZE = 16384;
    public static final int ROM_SIZE = 2;
    public static final int MEM_SIZE = RAM_SIZE + ROM_SIZE;

    public static final double[] MEMORY = new double[MEM_SIZE];

    public static double get(double addr){
        return MEMORY[Math.toIntExact(Math.round(Math.abs(addr)))];
    }

    public static void set(double addr, double value) {
        if (addr > RAM_SIZE) throw new RuntimeException("Tried writing to ROM");
        MEMORY[Math.toIntExact(Math.round(Math.abs(addr)))] = value;
    }

    public static double malloc(final double len) {
        for (int i = 0; i <= RAM_SIZE - len; i++) { // make sure block fits
            boolean match = true;
            for (int j = i; j < i + len; j++) {
                if (!Double.isNaN(get(j))) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return i;
            }
        }
        return Globals.NULL; // failed to allocate
    }
}
