package Simulator;

import java.awt.*;
import java.util.List;

public class SwitchModule extends CircuitComponant {
    public boolean isHigh = false;
    public final Pin outPin;

    public SwitchModule(int x, int y) {
        super("Switch", x, y, 52, 44);
        outPin = new Pin("OUT", this, width, height / 2);
        pins.add(outPin);
    }

    @Override
    public List<Pin> outputPins() {
        return List.of(outPin);
    }

    public void toggle() {
        isHigh = !isHigh;
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning || psu == null || !psu.outputEnabled) return;
        outPin.voltage = isHigh ? psu.setVoltage : 0.0;
        outPin.current = 0.02;
        outPin.driven = true;
    }

    
    public void draw(Graphics2D g, boolean selected) {
        int cx = x + width / 2;
        int cy = y + height / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotationDeg), cx, cy);

        g2.setColor(new Color(225, 228, 234));
        g2.fillRoundRect(cx - 26, cy - 22, 52, 44, 8, 8);
        g2.setColor(selected ? new Color(0, 120, 215) : Color.DARK_GRAY);
        g2.drawRoundRect(cx - 26, cy - 22, 52, 44, 8, 8);

        g2.setColor(isHigh ? new Color(45, 175, 85) : new Color(165, 170, 178));
        g2.fillRoundRect(cx - 18, cy - 11, 32, 22, 11, 11);

        g2.setColor(Color.WHITE);
        g2.fillOval(isHigh ? cx - 4 : cx - 16, cy - 9, 18, 18);

        g2.dispose();
    }
}
