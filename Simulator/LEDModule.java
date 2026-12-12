
import java.awt.*;

public class LEDModule extends CircuitComponant {
    public final Pin cathodePin;
    public final Pin anodePin;
    private boolean lit = false;

    public LEDModule(int x, int y) {
        super("LED", x, y, 36, 56);
        cathodePin = new Pin("Cathode (-)", this, 9, height);
        anodePin = new Pin("Anode (+)", this, 26, height); 
        pins.add(cathodePin);
        pins.add(anodePin);
    }

    
    public void rotate90() {
        rotationDeg = (rotationDeg + 90) % 360;
        int cx = x + width / 2;
        int cy = y + height / 2;

        if (rotationDeg == 0) {
            width = 36; height = 56;
            x = cx - width / 2; y = cy - height / 2;
            cathodePin.localX = 9;  cathodePin.localY = height;
            anodePin.localX = 26;   anodePin.localY = height;
        } else if (rotationDeg == 90) {
            width = 56; height = 36;
            x = cx - width / 2; y = cy - height / 2;
            cathodePin.localX = 0;  cathodePin.localY = 12;
            anodePin.localX = 0;    anodePin.localY = 24; 
        } else if (rotationDeg == 180) {
            width = 36; height = 56;
            x = cx - width / 2; y = cy - height / 2;
            cathodePin.localX = 26; cathodePin.localY = 0;
            anodePin.localX = 9;    anodePin.localY = 0;
        } else {
            width = 56; height = 36;
            x = cx - width / 2; y = cy - height / 2;
            cathodePin.localX = width; cathodePin.localY = 24;
            anodePin.localX = width;   anodePin.localY = 12; 
        }
    }

    
    public void evaluate(boolean simRunning, DcPowerSupply psu) {
        lit = simRunning
                && anodePin.getLevel() == SignalLevel.HIGH
                && cathodePin.getLevel() == SignalLevel.LOW;
    }

    
    public void draw(Graphics2D g, boolean selected) {
        int cx = x + width / 2;
        int cy = y + height / 2;

        g.setColor(Color.GRAY);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(cathodePin.getX(), cathodePin.getY(), cx, cy);
        g.drawLine(anodePin.getX(), anodePin.getY(), cx, cy);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(rotationDeg), cx, cy);

        g2.setColor(lit ? new Color(255, 45, 45) : new Color(155, 25, 25));
        g2.fillArc(cx - 12, cy - 22, 24, 24, 0, 180);
        g2.fillRect(cx - 12, cy - 10, 24, 12);

        g2.setColor(selected ? new Color(0, 120, 215) : new Color(110, 20, 20));
        g2.setStroke(new BasicStroke(selected ? 2f : 1f));
        g2.drawRoundRect(cx - 12, cy - 22, 24, 24, 12, 12);

        g2.dispose();
    }
}
