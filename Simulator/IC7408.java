package Simulator;

import java.util.List;

public class IC7408 extends LogicIC {
    public IC7408(int x, int y) {
        super("74HC08", "AND", x, y);
    }

    private void evalAnd(int aPin, int bPin, int yPin) {
        boolean a = dipPins[aPin].getLevel() == SignalLevel.HIGH;
        boolean b = dipPins[bPin].getLevel() == SignalLevel.HIGH;
        driveOutput(yPin, a && b);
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
        evalAnd(1, 2, 3);
        evalAnd(4, 5, 6);
        evalAnd(9, 10, 8);
        evalAnd(12, 13, 11);
    }
}
