package Simulator;

import java.awt.*;

public class DcPowerSupply extends CircuitComponant {
    public double setVoltage = 5.0;
    public double currentLimit = 2.0;
    public double liveCurrent = 0.0;
    public boolean outputEnabled = true;

    public final Pin posPin;
    public final Pin negPin;

    public DcPowerSupply(int x, int y) {
        super("Power Supply", x, y, 136, 156);
        posPin = new Pin("+", this, width - 38, height - 12);
        negPin = new Pin("-", this, width - 16, height - 12);
        pins.add(posPin);
        pins.add(negPin);
    }

    public void applyOutputs(boolean simRunning) {
        if (!simRunning || !outputEnabled) return;
        posPin.voltage = setVoltage;
        posPin.current = currentLimit;
        posPin.driven = true;

        negPin.voltage = 0.0;
        negPin.current = currentLimit;
        negPin.driven = true;
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning || !outputEnabled) {
            liveCurrent = 0.0;
            return;
        }
        liveCurrent = posPin.driven ? Math.min(0.05, currentLimit) : 0.0;
    }

    
    public void draw(Graphics2D g, boolean selected) {
        g.setColor(new Color(214, 219, 226));
        g.fillRoundRect(x, y, width, height, 10, 10);
        g.setColor(selected ? new Color(0, 120, 215) : new Color(130, 138, 148));
        g.setStroke(new BasicStroke(selected ? 2.5f : 1.5f));
        g.drawRoundRect(x, y, width, height, 10, 10);

        g.setColor(new Color(185, 198, 208));
        g.fillRoundRect(x + 10, y + 12, 74, 42, 4, 4);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(x + 10, y + 12, 74, 42, 4, 4);
        g.setColor(new Color(20, 30, 40));
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.drawString(String.format("%5.2f V", outputEnabled ? setVoltage : 0.0), x + 15, y + 38);

        g.setColor(new Color(185, 198, 208));
        g.fillRoundRect(x + 10, y + 62, 74, 42, 4, 4);
        g.setColor(Color.DARK_GRAY);
        g.drawRoundRect(x + 10, y + 62, 74, 42, 4, 4);
        g.setColor(new Color(20, 30, 40));
        g.drawString(String.format("%5.2f A", liveCurrent), x + 15, y + 88);

        drawKnob(g, x + 108, y + 33);
        drawKnob(g, x + 108, y + 83);

        g.setColor(new Color(55, 60, 68));
        g.fillRoundRect(x + 12, y + 122, 42, 20, 10, 10);
        g.setColor(outputEnabled ? new Color(70, 200, 110) : new Color(180, 185, 192));
        g.fillOval(outputEnabled ? x + 35 : x + 14, y + 124, 16, 16);

        g.setColor(new Color(210, 45, 45));
        g.fillOval(posPin.getX() - 6, posPin.getY() - 6, 12, 12);
        g.setColor(new Color(35, 38, 42));
        g.fillOval(negPin.getX() - 6, negPin.getY() - 6, 12, 12);
    }

    private void drawKnob(Graphics2D g, int cx, int cy) {
        g.setColor(new Color(165, 172, 180));
        g.fillOval(cx - 14, cy - 14, 28, 28);
        g.setColor(Color.GRAY);
        g.drawOval(cx - 14, cy - 14, 28, 28);
        g.setColor(Color.DARK_GRAY);
        g.drawLine(cx, cy, cx + 8, cy - 8);
    }
}
