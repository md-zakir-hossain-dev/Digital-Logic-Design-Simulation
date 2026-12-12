package Simulator;

import java.util.List;

public class IC7404 extends LogicIC {
    public IC7404(int x, int y) {
        super("74HC04", "NOT", x, y);
    }

    private void evalNot(int aPin, int yPin) {
        boolean a = dipPins[aPin].getLevel() == SignalLevel.HIGH;
        driveOutput(yPin, !a);
    }

    
    public List<Pin> outputPins() {
        return List.of(dipPins[2], dipPins[4], dipPins[6], dipPins[8], dipPins[10], dipPins[12]);
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning || !isPowered()) {
            releaseOutput(2);
            releaseOutput(4);
            releaseOutput(6);
            releaseOutput(8);
            releaseOutput(10);
            releaseOutput(12);
            return;
        }
        
        evalNot(1, 2);
        evalNot(3, 4);
        evalNot(5, 6);
        evalNot(9, 8);
        evalNot(11, 10);
        evalNot(13, 12);
    }
}
