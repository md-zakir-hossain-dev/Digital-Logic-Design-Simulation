package Simulator;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Wire {
    public final Pin startPin;
    public final Pin endPin;
    public final List<Point> bendPoints = new ArrayList<>();
    public Color color;

    public Wire(Pin startPin, Pin endPin, List<Point> bends, Color color) {
        this.startPin = startPin;
        this.endPin = endPin;
        if (bends != null) {
            this.bendPoints.addAll(bends);
        }
        this.color = color;
    }

    public void propagate() {
        if (startPin.driven && !endPin.driven) {
            endPin.voltage = startPin.voltage;
            endPin.current = startPin.current;
            endPin.driven = true;
        } else if (endPin.driven && !startPin.driven) {
            startPin.voltage = endPin.voltage;
            startPin.current = endPin.current;
            startPin.driven = true;
        }
    }

    public void draw(Graphics2D g, boolean simRunning) {
        g.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (simRunning) {
            SignalLevel lvl = startPin.getLevel();
            if (lvl == SignalLevel.HIGH) {
                g.setColor(new Color(220, 40, 40));
            } else if (lvl == SignalLevel.LOW) {
                g.setColor(new Color(25, 65, 165));
            } else {
                g.setColor(color);
            }
        } else {
            g.setColor(color);
        }

        Point prev = startPin.getPoint();
        for (Point bp : bendPoints) {
            g.drawLine(prev.x, prev.y, bp.x, bp.y);
            g.fillOval(bp.x - 3, bp.y - 3, 6, 6);
            prev = bp;
        }
        Point end = endPin.getPoint();
        g.drawLine(prev.x, prev.y, end.x, end.y);
    }
}
