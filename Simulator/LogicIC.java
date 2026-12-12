package Simulator;

import java.awt.*;

public abstract class LogicIC extends CircuitComponant {
    protected final String partNumber;
    protected final String gateName;
    protected final Pin[] dipPins = new Pin[15];

    public LogicIC(String partNumber, String gateName, int x, int y) {
        super(partNumber, x, y, 118, 26);
        this.partNumber = partNumber;
        this.gateName = gateName;

        for (int i = 1; i <= 7; i++) {
            Pin p = new Pin("P" + i, this, 8 + (i - 1) * 17, height);
            dipPins[i] = p;
            pins.add(p);
        }
        for (int idx = 0; idx < 7; idx++) {
            int pinNum = 14 - idx;
            Pin p = new Pin("P" + pinNum, this, 8 + idx * 17, 0);
            dipPins[pinNum] = p;
            pins.add(p);
        }
    }

    protected boolean isPowered() {
        return dipPins[14].getLevel() == SignalLevel.HIGH && dipPins[7].getLevel() == SignalLevel.LOW;
    }

    protected void driveOutput(int pinNum, boolean high) {
        Pin out = dipPins[pinNum];
        out.voltage = high ? 5.0 : 0.0;
        out.current = 0.02;
        out.driven = true;
    }

    protected void releaseOutput(int pinNum) {
        Pin out = dipPins[pinNum];
        out.voltage = 0.0;
        out.current = 0.0;
        out.driven = false;
    }

    
    public void draw(Graphics2D g, boolean selected) {
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 1; i <= 14; i++) {
            Pin p = dipPins[i];
            g.fillRect(p.getX() - 2, p.getY() - 3, 4, 6);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotationDeg), x + width / 2.0, y + height / 2.0);

        g2.setColor(new Color(36, 37, 40));
        g2.fillRoundRect(x, y + 2, width, height - 4, 4, 4);
        g2.setColor(selected ? new Color(0, 120, 215) : Color.BLACK);
        g2.setStroke(new BasicStroke(selected ? 2.2f : 1.2f));
        g2.drawRoundRect(x, y + 2, width, height - 4, 4, 4);

        g2.setColor(new Color(22, 23, 25));
        g2.fillArc(x - 3, y + height / 2 - 4, 6, 8, -90, 180);
        g2.setColor(Color.LIGHT_GRAY);
        g2.fillOval(x + 7, y + height - 8, 4, 4);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString(partNumber, x + 38, y + height / 2 + 4);

        g2.dispose();
    }
}
