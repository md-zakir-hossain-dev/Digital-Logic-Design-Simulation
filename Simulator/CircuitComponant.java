package Simulator;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class CircuitComponant {
    public String displayName;
    public int x;
    public int y;
    public int width;
    public int height;
    public int rotationDeg = 0;
    public final List<Pin> pins = new ArrayList<>();

    public CircuitComponant(String displayName, int x, int y, int width, int height) {
        this.displayName = displayName;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void rotate90() {
        rotationDeg = (rotationDeg + 90) % 360;

        int cx = x + width / 2;
        int cy = y + height / 2;

        int oldW = width;
        int oldH = height;

        width = oldH;
        height = oldW;

        x = cx - width / 2;
        y = cy - height / 2;

        for (Pin p : pins) {
            int oldRx = p.localX - oldW / 2;
            int oldRy = p.localY - oldH / 2;

            int newRx = -oldRy;
            int newRy = oldRx;

            p.localX = width / 2 + newRx;
            p.localY = height / 2 + newRy;
        }
    }

    public List<Pin> outputPins() {
        return List.of();
    }

    public boolean contains(int mx, int my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public Pin findPinAt(int mx, int my, int radius) {
        for (Pin p : pins) {
            if (Math.hypot(mx - p.getX(), my - p.getY()) <= radius) {
                return p;
            }
        }
        return null;
    }

    public abstract void evaluate(boolean simRunning, DcPowerSupply psu);
    public abstract void draw(Graphics2D g, boolean selected);
}
