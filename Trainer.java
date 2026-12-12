package Simulator;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class TrainerBoard extends CircuitComponant {
    private static final Color GOLD = new Color(225, 190, 70);

    /** Switch module gulor jonno board er nijer 5V supply */
    public final DcPowerSupply supply = new DcPowerSupply(0, 0);

    private final Pin[] ledPins = new Pin[8];
    private final Pin[] dataPins = new Pin[8];
    private final Pin[] pulsePins = new Pin[2];
    private final Pin vcc;
    private final Pin gnd;
    private final boolean[] data = new boolean[8];
    private final boolean[] pulse = new boolean[2];
    private final boolean[] lit = new boolean[8];

    public TrainerBoard(int x, int y) {
        super("Trainer Board", x, y, 990, 540);
        for (int i = 0; i < 8; i++) {
            ledPins[i] = pin("LED" + i, 305 + i * 55, 108);
            dataPins[i] = pin("D" + i, 305 + i * 55, 425);
        }
        pulsePins[0] = pin("PULSE A", 70, 425);
        pulsePins[1] = pin("PULSE B", 150, 425);
        vcc = pin("+5V", 870, 190);
        gnd = pin("GND", 930, 190);
    }

    private Pin pin(String name, int px, int py) {
        Pin p = new Pin(name, this, px, py);
        pins.add(p);
        return p;
    }

    @Override
    public List<Pin> outputPins() {
        List<Pin> out = new ArrayList<>(List.of(dataPins));
        out.addAll(List.of(pulsePins));
        out.add(vcc);
        out.add(gnd);
        return out;
    }

    @Override
    public void rotate90() {
        // board ghorano jabe na
    }

    /** Switch e click porle true */
    public boolean press(int mx, int my) {
        int rx = mx - x, ry = my - y;
        for (int i = 0; i < 8; i++) {
            if (Math.abs(rx - (305 + i * 55)) <= 14 && Math.abs(ry - 470) <= 26) {
                data[i] = !data[i];
                return true;
            }
        }
        for (int i = 0; i < 2; i++) {
            if (Math.hypot(rx - (70 + i * 80), ry - 470) <= 22) {
                pulse[i] = true;
                return true;
            }
        }
        return false;
    }

    /** Pulse switch chere dile true */
    public boolean release() {
        boolean was = pulse[0] || pulse[1];
        pulse[0] = pulse[1] = false;
        return was;
    }

    @Override
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        for (int i = 0; i < 8; i++) {
            lit[i] = simRunning && ledPins[i].getLevel() == SignalLevel.HIGH;
        }
        if (!simRunning) return;
        for (int i = 0; i < 8; i++) drive(dataPins[i], data[i]);
        for (int i = 0; i < 2; i++) drive(pulsePins[i], pulse[i]);
        drive(vcc, true);
        drive(gnd, false);
    }

    private void drive(Pin p, boolean high) {
        p.voltage = high ? 5.0 : 0.0;
        p.driven = true;
    }

    @Override
    public void draw(Graphics2D g0, boolean selected) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);

        // kather frame ar kalo panel
        g.setPaint(new GradientPaint(0, 0, new Color(176, 108, 62), width, 0, new Color(130, 72, 40)));
        g.fillRoundRect(0, 0, width, height, 18, 18);
        g.setPaint(new GradientPaint(0, 0, new Color(38, 40, 44), 0, height, new Color(18, 19, 22)));
        g.fillRoundRect(16, 8, width - 32, height - 16, 10, 10);

        text(g, "PORTABLE DIGITAL LABORATORY", 495, 34, 17);
        text(g, "8 BIT LED DISPLAY", 495, 56, 11);
        text(g, "PULSE SWITCHES", 110, 515, 11);
        text(g, "DATA SWITCHES", 495, 520, 11);
        text(g, "POWER", 900, 160, 11);
        text(g, "+5V", 870, 218, 11);
        text(g, "GND", 930, 218, 11);

        for (int i = 0; i < 8; i++) {
            int cx = 305 + i * 55;
            drawLed(g, cx, 80, lit[i]);
            text(g, "L" + i, cx, 130, 10);
            text(g, "D" + i, cx, 410, 10);
            drawToggle(g, cx, 470, data[i]);
        }
        for (int i = 0; i < 2; i++) {
            int cx = 70 + i * 80;
            g.setColor(new Color(175, 178, 185));
            g.fillOval(cx - 22, 448, 44, 44);
            g.setColor(pulse[i] ? new Color(130, 20, 20) : new Color(220, 45, 45));
            int r = pulse[i] ? 14 : 16;
            g.fillOval(cx - r, 470 - r, 2 * r, 2 * r);
        }

        // wire lagabar socket
        for (Pin p : pins) {
            g.setColor(GOLD);
            g.fillOval(p.localX - 6, p.localY - 6, 12, 12);
            g.setColor(Color.BLACK);
            g.fillOval(p.localX - 3, p.localY - 3, 6, 6);
        }
        g.dispose();
    }

    private void drawLed(Graphics2D g, int cx, int cy, boolean on) {
        if (on) {
            g.setPaint(new RadialGradientPaint(new Point2D.Float(cx, cy), 24f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 60, 60, 210), new Color(255, 0, 0, 0)}));
            g.fillOval(cx - 24, cy - 24, 48, 48);
        }
        g.setPaint(new GradientPaint(cx - 8, cy - 8,
                on ? new Color(255, 190, 180) : new Color(170, 70, 70),
                cx + 8, cy + 8,
                on ? new Color(230, 20, 20) : new Color(80, 10, 10)));
        g.fillOval(cx - 10, cy - 10, 20, 20);
    }

    private void drawToggle(Graphics2D g, int cx, int cy, boolean up) {
        g.setColor(new Color(180, 184, 190));
        g.fillOval(cx - 12, cy - 12, 24, 24);
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(225, 228, 232));
        int ty = cy + (up ? -22 : 22);
        g.drawLine(cx, cy, cx, ty);
        text(g, up ? "1" : "0", cx + 20, cy + 4, 11);
    }

    private void text(Graphics2D g, String s, int cx, int y, int size) {
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        g.setColor(GOLD);
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }
}
