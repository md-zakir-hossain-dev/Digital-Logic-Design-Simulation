package Simulator;

import java.awt.Point;

public class Pin {
    public final String name;
    public final CircuitComponant owner;
    public int localX;
    public int localY;

    public double voltage = 0.0;
    public double current = 0.0;
    public boolean driven = false;
    public Pin snappedTarget = null;

    public Pin(String name, CircuitComponant owner, int localX, int localY) {
        this.name = name;
        this.owner = owner;
        this.localX = localX;
        this.localY = localY;
    }

    public int getX() {
        return owner.x + localX;
    }

    public int getY() {
        return owner.y + localY;
    }

    public Point getPoint() {
        return new Point(getX(), getY());
    }

    public void reset() {
        this.voltage = 0.0;
        this.current = 0.0;
        this.driven = false;
    }

    public SignalLevel getLevel() {
        if (!driven) return SignalLevel.FLOATING;
        if (voltage >= 2.0) return SignalLevel.HIGH;
        if (voltage <= 0.8) return SignalLevel.LOW;
        return SignalLevel.FLOATING;
    }

    public String getStatusText() {
        if (!driven) return name + " [OPEN]";
        return String.format("%s: %.1fV [%s]", name, voltage, getLevel().name());
    }
}
