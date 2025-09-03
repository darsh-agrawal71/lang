package packet;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Packet {
    public static final byte HORN_MASK = 0b1000;
    private byte ctrl;
    private byte speed;
    private byte angle;

    public Packet(boolean horn, OpCode op, byte speed, byte angle) {
        this.ctrl = (byte) ((horn ? HORN_MASK : 0) | OpCode.toByte(op));
        this.speed = speed;
        this.angle = angle;
    }

    private byte getCtrl() {
        return ctrl;
    }

    private void setCtrl(byte ctrl) {
        this.ctrl = ctrl;
    }

    public boolean getHorn() {
        return (getCtrl() & HORN_MASK) > 0;
    }

    public void setHorn(boolean horn) {
        setCtrl((byte) (getCtrl() & ~HORN_MASK | (horn ? HORN_MASK : 0)));
    }

    public OpCode getOpCode() {
        return OpCode.fromByte((byte) (getCtrl() & OpCode.MASK));
    }

    public void setOpCode(OpCode op) {
        setCtrl((byte) (getCtrl() & ~OpCode.MASK | OpCode.toByte(op)));
    }

    public byte getSpeed() {
        return speed;
    }

    public void setSpeed(byte speed) {
        this.speed = speed;
    }

    public byte getAngle() {
        return angle;
    }

    public void setAngle(byte angle) {
        this.angle = angle;
    }

    public void write(OutputStream o) throws IOException {
        o.write(new byte[]{getCtrl(), getSpeed(), getAngle()});
        o.flush();
    }

    public void writef(OutputStream o) throws IOException {
        o.write(
                ((getHorn() ? "H " : "") +
                        getOpCode().name() +
                        ' ' +
                        (getSpeed() & 0xFF) +
                        ' ' +
                        (getAngle() & 0xFF))
                        .getBytes(StandardCharsets.US_ASCII)
        );
        o.flush();
    }
}
