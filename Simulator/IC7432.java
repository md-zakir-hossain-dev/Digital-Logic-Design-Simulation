package Simulator;

import java.util.List;

public class IC7432 extends LogicIC {
    public IC7432(int x, int y) {
        super("74HC32", "OR", x, y);
    }

    private void evalOr(int aPin, int bPin, int yPin) {
        boolean a = dipPins[aPin].getLevel() == SignalLevel.HIGH;
        boolean b = dipPins[bPin].getLevel() == SignalLevel.HIGH;
        driveOutput(yPin, a || b);
    }

    
    public List<Pin> outputPins() {
        return List.of(dipPins[3], dipPins[6], dipPins[8], dipPins[11]);
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning || !isPowered()) {
            releaseOutput(3);
            releaseOutput(6);
            releaseOutput(8);
            releaseOutput(11);
            return;
        }
        evalOr(1, 2, 3);
        evalOr(4, 5, 6);
        evalOr(9, 10, 8);
        evalOr(12, 13, 11);
    }
}
