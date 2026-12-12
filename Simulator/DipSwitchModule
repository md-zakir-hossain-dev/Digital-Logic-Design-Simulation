package Simulator;

import java.awt.*;
import java.util.List;

public class DipSwitchModule extends CircuitComponant {
    public final boolean[] switchOn = new boolean[4];
    private final Pin[] outPins = new Pin[4];

    public DipSwitchModule(int x, int y) {
        super("DIP Switch", x, y, 74, 54);
        for (int i = 0; i < 4; i++) {
            Pin p = new Pin("SW" + (i + 1), this, 11 + i * 17, height);
            outPins[i] = p;
            pins.add(p);
        }
    }

    
    public List<Pin> outputPins() {
        return List.of(outPins);
    }

    
    public void rotate90() {
        rotationDeg = (rotationDeg + 90) % 360;
        int cx = x + width / 2;
        int cy = y + height / 2;

        if (rotationDeg == 0) {
            width = 74; height = 54;
            x = cx - width / 2; y = cy - height / 2;
            for (int i = 0; i < 4; i++) {
                outPins[i].localX = 11 + i * 17;
                outPins[i].localY = height;
            }
        } else if (rotationDeg == 90) {
            width = 54; height = 60;
            x = cx - width / 2; y = cy - height / 2;
            for (int i = 0; i < 4; i++) {
                outPins[i].localX = 0;
                outPins[i].localY = 12 + i * 12;
            }
        } else if (rotationDeg == 180) {
            width = 74; height = 54;
            x = cx - width / 2; y = cy - height / 2;
            for (int i = 0; i < 4; i++) {
                outPins[i].localX = width - (11 + i * 17);
                outPins[i].localY = 0;
            }
        } else {
            width = 54; height = 60;
            x = cx - width / 2; y = cy - height / 2;
            for (int i = 0; i < 4; i++) {
                outPins[i].localX = width;
                outPins[i].localY = height - (12 + i * 12);
            }
        }
    }

    public void toggleSwitchAt(int mx, int my) {
        if ((rotationDeg % 180) == 0) {
            for (int i = 0; i < 4; i++) {
                int sx = x + 6 + i * 17;
                if (mx >= sx && mx <= sx + 10 && my >= y + 10 && my <= y + 36) {
                    switchOn[i] = !switchOn[i];
                    return;
                }
            }
        } else {
            for (int i = 0; i < 4; i++) {
                int sy = y + 7 + i * 12;
                if (my >= sy && my <= sy + 10 && mx >= x + 10 && mx <= x + 44) {
                    switchOn[i] = !switchOn[i];
                    return;
                }
            }
        }
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        if (!simRunning || psu == null || !psu.outputEnabled) return;
        for (int i = 0; i < 4; i++) {
            outPins[i].voltage = switchOn[i] ? psu.setVoltage : 0.0;
            outPins[i].current = 0.02;
            outPins[i].driven = true;
        }
    }

    
    public void draw(Graphics2D g, boolean selected) {
        int cx = x + width / 2;
        int cy = y + height / 2;

        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < 4; i++) {
            Pin p = outPins[i];
            g.fillRect(p.getX() - 2, p.getY() - 2, 4, 4);
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotationDeg), cx, cy);

        g2.setColor(new Color(215, 45, 45));
        g2.fillRoundRect(cx - 37, cy - 23, 74, 46, 5, 5);
        g2.setColor(selected ? new Color(0, 120, 215) : new Color(135, 25, 25));
        g2.setStroke(new BasicStroke(selected ? 2.5f : 1.5f));
        g2.drawRoundRect(cx - 37, cy - 23, 74, 46, 5, 5);

        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
        for (int i = 0; i < 4; i++) {
            int sx = cx - 31 + i * 17;
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(i + 1), sx + 2, cy - 13);
            g2.setColor(new Color(235, 238, 242));
            g2.fillRect(sx, cy - 10, 10, 22);
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(sx + 1, switchOn[i] ? cy - 8 : cy + 2, 8, 8);
        }

        g2.dispose();
    }
}
