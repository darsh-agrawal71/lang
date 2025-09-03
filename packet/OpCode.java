package packet;

public enum OpCode {
    STOP,
    FORWARD,
    LEFT,
    RIGHT,
    BACKWARD;

    public static final byte MASK = 0b111;

    public static byte toByte(OpCode op) {
        return (byte) op.ordinal();
    }

    public static OpCode fromByte(byte op) {
        return values()[op];
    }
}
