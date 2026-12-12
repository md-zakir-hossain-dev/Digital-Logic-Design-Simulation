package Simulator;

import java.awt.*;

public class ResistorModule extends CircuitComponant {
    public double resistanceOhms = 1000.0;
    public final Pin pin1;
    public final Pin pin2;

    public ResistorModule(int x, int y) {
        // Vertical span = 48px (4 * 12px = Row A to Row E)
        super("Resistor", x, y, 24, 48);
        pin1 = new Pin("Terminal 1", this, width / 2, height);
        pin2 = new Pin("Terminal 2", this, width / 2, 0);
        pins.add(pin1);
        pins.add(pin2);
    }

    @Override
    public void rotate90() {
        rotationDeg = (rotationDeg + 90) % 360;
        int cx = x + width / 2;
        int cy = y + height / 2;
        boolean horizontal = (rotationDeg % 180) == 90;

        if (horizontal) {
            // Horizontal span = 51px (3 * 17px = exact 3 columns apart)
            width = 51;
            height = 24;
            x = cx - width / 2;
            y = cy - height / 2;
            if (rotationDeg == 90) {
                pin1.localX = 0;
                pin1.localY = height / 2;
                pin2.localX = width;
                pin2.localY = height / 2;
            } else {
                pin1.localX = width;
                pin1.localY = height / 2;
                pin2.localX = 0;
                pin2.localY = height / 2;
            }
        } else {
            // Vertical span = 48px (4 * 12px = exact 4 rows apart)
            width = 24;
            height = 48;
            x = cx - width / 2;
            y = cy - height / 2;
            if (rotationDeg == 0) {
                pin1.localX = width / 2;
                pin1.localY = height;
                pin2.localX = width / 2;
                pin2.localY = 0;
            } else {
                pin1.localX = width / 2;
                pin1.localY = 0;
                pin2.localX = width / 2;
                pin2.localY = height;
            }
        }
    }

    @Override
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning) return;
        if (pin1.driven && !pin2.driven) {
            pin2.voltage = pin1.voltage;
            pin2.current = pin1.current;
            pin2.driven = true;
        } else if (pin2.driven && !pin1.driven) {
            pin1.voltage = pin2.voltage;
            pin1.current = pin2.current;
            pin1.driven = true;
        }
    }

    @Override
    public void draw(Graphics2D g, boolean selected) {
        int cx = x + width / 2;
        int cy = y + height / 2;
        boolean horizontal = (rotationDeg % 180) == 90;

        g.setColor(Color.GRAY);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(pin1.getX(), pin1.getY(), cx, cy);
        g.drawLine(pin2.getX(), pin2.getY(), cx, cy);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotationDeg), cx, cy);

        g2.setColor(new Color(85, 165, 235));
        g2.fillRoundRect(cx - 7, cy - 14, 14, 28, 6, 6);
        g2.setColor(selected ? new Color(0, 120, 215) : new Color(45, 95, 145));
        g2.drawRoundRect(cx - 7, cy - 14, 14, 28, 6, 6);

        g2.setColor(new Color(140, 75, 25));
        g2.fillRect(cx - 6, cy - 9, 12, 3);
        g2.setColor(Color.BLACK);
        g2.fillRect(cx - 6, cy - 3, 12, 3);
        g2.setColor(new Color(210, 40, 40));
        g2.fillRect(cx - 6, cy + 3, 12, 3);
        g2.setColor(new Color(215, 175, 40));
        g2.fillRect(cx - 6, cy + 8, 12, 3);

        g2.dispose();
        // ডট যেন হোল পজিশন স্পষ্ট দেখায়
        g.setColor(Color.DARK_GRAY);
        g.fillOval(pin1.getX() - 2, pin1.getY() - 2, 4, 4);
        g.fillOval(pin2.getX() - 2, pin2.getY() - 2, 4, 4);
    }
}
