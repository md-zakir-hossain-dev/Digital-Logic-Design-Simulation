package Simulator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class CircuitCanvas extends JPanel {
    private static final long serialVersionUID = 1L;

    public final List<CircuitComponant> components = new ArrayList<>();
    public final List<Wire> wires = new ArrayList<>();
    public CircuitComponant selectedComponent = null;
    public Color selectedWireColor = new Color(45, 165, 65);
    public boolean simulationRunning = false;

    private CircuitComponant draggedComponent = null;
    private int dragOffsetX, dragOffsetY;

    private Pin wireStartPin = null;
    private final List<Point> activeBendPoints = new ArrayList<>();
    private Point currentMousePoint = null;
    private String statusText = "Click pin to start wire, click canvas to bend, click target pin to finish (R = Rotate)";

    private final JPanel inspectorCard = new JPanel();
    private final JTextField nameField = new JTextField(10);
    private final JTextField param1Field = new JTextField(6);
    private final JTextField param2Field = new JTextField(6);
    private final JLabel param1Label = new JLabel("Voltage");
    private final JLabel param2Label = new JLabel("Current");

    public CircuitCanvas() {
        setBackground(new Color(246, 247, 249));
        setLayout(null);
        setFocusable(true);
        setupInspectorCard();

        addKeyListener(new KeyAdapter() {
            
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    rotateSelected();
                } else if (e.getKeyCode() == KeyEvent.VK_DELETE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    deleteSelected();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    wireStartPin = null;
                    activeBendPoints.clear();
                    clearBreadboardHighlight();
                    BreadBoard bb = getBreadBoard();
                    if (bb != null) {
                        bb.setSelectedPin(null);
                    }
                    repaint();
                }
            }
        });

        MouseAdapter adapter = new MouseAdapter() {
            
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                int mx = e.getX();
                int my = e.getY();
                currentMousePoint = new Point(mx, my);

                if (SwingUtilities.isRightMouseButton(e) && wireStartPin != null) {
                    wireStartPin = null;
                    activeBendPoints.clear();
                    clearBreadboardHighlight();
                    repaint();
                    return;
                }

                for (CircuitComponant comp : components) {
                    Pin clickedPin = comp.findPinAt(mx, my, 6);
                    if (clickedPin != null) {
                        if (wireStartPin == null) {
                            wireStartPin = clickedPin;
                            activeBendPoints.clear();
                        } else if (clickedPin != wireStartPin) {
                            wires.add(new Wire(wireStartPin, clickedPin, activeBendPoints, selectedWireColor));
                            wireStartPin = null;
                            activeBendPoints.clear();
                            clearBreadboardHighlight();
                            runSimulation();
                        }
                        repaint();
                        return;
                    }
                }

                if (wireStartPin != null) {
                    activeBendPoints.add(new Point(mx, my));
                    repaint();
                    return;
                }

                TrainerBoard tb = getTrainer();
                if (tb != null && tb.press(mx, my)) {
                    runSimulation();
                    repaint();
                    return;
                }

                for (int i = components.size() - 1; i >= 0; i--) {
                    CircuitComponant comp = components.get(i);
                    if (comp instanceof BreadBoard || comp instanceof TrainerBoard) {
                        continue;
                    }
                    if (comp.contains(mx, my)) {
                        selectedComponent = comp;
                        if (comp instanceof SwitchModule) {
                            ((SwitchModule) comp).toggle();
                        } else if (comp instanceof DipSwitchModule) {
                            ((DipSwitchModule) comp).toggleSwitchAt(mx, my);
                        }
                        draggedComponent = comp;
                        dragOffsetX = mx - comp.x;
                        dragOffsetY = my - comp.y;
                        positionInspectorCard();
                        runSimulation();
                        repaint();
                        return;
                    }
                }

                BreadBoard bb = getBreadBoard();
                if (bb != null) {
                    Pin clickedHole = bb.findSnapPin(mx, my, 7);
                    if (clickedHole != null) {
                        bb.setSelectedPin(clickedHole);
                        selectedComponent = null;
                        inspectorCard.setVisible(false);
                        statusText = "Selected Hole: " + clickedHole.name + " (" + clickedHole.getStatusText() + ")";
                        repaint();
                        return;
                    }
                    if (bb.contains(mx, my)) {
                        selectedComponent = bb;
                        draggedComponent = bb;
                        dragOffsetX = mx - bb.x;
                        dragOffsetY = my - bb.y;
                        positionInspectorCard();
                        repaint();
                        return;
                    }
                }

                selectedComponent = null;
                inspectorCard.setVisible(false);
                repaint();
            }

            
            public void mouseDragged(MouseEvent e) {
                currentMousePoint = e.getPoint();
                if (draggedComponent != null) {
                    draggedComponent.x = e.getX() - dragOffsetX;
                    draggedComponent.y = e.getY() - dragOffsetY;
                    snapToBreadboard(draggedComponent, false);
                    positionInspectorCard();
                    repaint();
                }
            }

            
            public void mouseReleased(MouseEvent e) {
                TrainerBoard tb = getTrainer();
                if (tb != null && tb.release()) {
                    runSimulation();
                    repaint();
                }
                if (draggedComponent != null) {
                    snapToBreadboard(draggedComponent, true);
                    positionInspectorCard();
                    runSimulation();
                    clearBreadboardHighlight();
                    draggedComponent = null;
                    repaint();
                }
            }

            
            public void mouseMoved(MouseEvent e) {
                currentMousePoint = e.getPoint();
                if (wireStartPin != null) {
                    updateBreadboardHighlight(e.getX(), e.getY());
                    repaint();
                    return;
                }

                for (CircuitComponant comp : components) {
                    if (comp instanceof BreadBoard) continue;
                    Pin p = comp.findPinAt(e.getX(), e.getY(), 7);
                    if (p != null) {
                        clearBreadboardHighlight();
                        String snap = (p.snappedTarget != null) ? " [In " + p.snappedTarget.name + "]" : "";
                        statusText = comp.displayName + " -> " + p.getStatusText() + snap;
                        repaint();
                        return;
                    }
                }

                BreadBoard bb = getBreadBoard();
                if (bb != null) {
                    Pin hoverHole = bb.findSnapPin(e.getX(), e.getY(), 7);
                    bb.setHighlightedPin(hoverHole);
                    if (hoverHole != null) {
                        statusText = "Breadboard Hole: " + hoverHole.name + " (" + hoverHole.getStatusText() + ")";
                        repaint();
                        return;
                    }
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void setupInspectorCard() {
        inspectorCard.setVisible(false);
        inspectorCard.setBackground(Color.WHITE);
        inspectorCard.setBorder(BorderFactory.createLineBorder(new Color(0, 120, 215), 2));
        inspectorCard.setLayout(new GridLayout(3, 2, 4, 4));

        nameField.addActionListener(e -> applyInspectorValues());
        param1Field.addActionListener(e -> applyInspectorValues());
        param2Field.addActionListener(e -> applyInspectorValues());

        inspectorCard.add(new JLabel("Name"));
        inspectorCard.add(nameField);
        inspectorCard.add(param1Label);
        inspectorCard.add(param1Field);
        inspectorCard.add(param2Label);
        inspectorCard.add(param2Field);

        add(inspectorCard);
    }

    private void positionInspectorCard() {
        if (selectedComponent == null) {
            inspectorCard.setVisible(false);
            return;
        }
        nameField.setText(selectedComponent.displayName);

        if (selectedComponent instanceof DcPowerSupply) {
            DcPowerSupply psu = (DcPowerSupply) selectedComponent;
            param1Label.setText("Voltage");
            param2Label.setText("Current");
            param1Field.setText(String.valueOf(psu.setVoltage));
            param2Field.setText(String.valueOf(psu.currentLimit));
            param2Label.setVisible(true);
            param2Field.setVisible(true);
            inspectorCard.setSize(185, 84);
        } else if (selectedComponent instanceof ResistorModule) {
            ResistorModule res = (ResistorModule) selectedComponent;
            param1Label.setText("Resistance");
            param1Field.setText(String.valueOf(res.resistanceOhms));
            param2Label.setVisible(false);
            param2Field.setVisible(false);
            inspectorCard.setSize(185, 62);
        } else {
            param1Label.setText("Type");
            param1Field.setText(selectedComponent.getClass().getSimpleName());
            param2Label.setVisible(false);
            param2Field.setVisible(false);
            inspectorCard.setSize(185, 62);
        }

        int ix = Math.min(getWidth() - inspectorCard.getWidth() - 10, selectedComponent.x + selectedComponent.width + 10);
        int iy = Math.max(10, selectedComponent.y);
        inspectorCard.setLocation(Math.max(10, ix), iy);
        inspectorCard.setVisible(true);
    }

    private void applyInspectorValues() {
        if (selectedComponent == null) return;
        selectedComponent.displayName = nameField.getText().trim();
        try {
            if (selectedComponent instanceof DcPowerSupply) {
                DcPowerSupply psu = (DcPowerSupply) selectedComponent;
                psu.setVoltage = Double.parseDouble(param1Field.getText().trim());
                psu.currentLimit = Double.parseDouble(param2Field.getText().trim());
            } else if (selectedComponent instanceof ResistorModule) {
                ResistorModule res = (ResistorModule) selectedComponent;
                res.resistanceOhms = Double.parseDouble(param1Field.getText().trim());
            }
        } catch (NumberFormatException ignored) {
        }
        runSimulation();
        repaint();
    }

    private BreadBoard getBreadBoard() {
        for (CircuitComponant c : components) {
            if (c instanceof BreadBoard) return (BreadBoard) c;
        }
        return null;
    }

    private TrainerBoard getTrainer() {
        for (CircuitComponant c : components) {
            if (c instanceof TrainerBoard) return (TrainerBoard) c;
        }
        return null;
    }

    private DcPowerSupply findFirstPsu() {
        for (CircuitComponant c : components) {
            if (c instanceof DcPowerSupply) return (DcPowerSupply) c;
        }
        TrainerBoard tb = getTrainer();
        return tb != null ? tb.supply : null;
    }

    private void snapToBreadboard(CircuitComponant comp, boolean applySnap) {
        if (comp instanceof BreadBoard || comp instanceof DcPowerSupply) return;
        BreadBoard bb = getBreadBoard();
        if (bb == null) return;

        for (Pin p : comp.pins) {
            Pin hole = bb.findSnapPin(p.getX(), p.getY(), 10);
            if (hole != null) {
                if (applySnap) {
                    comp.x += hole.getX() - p.getX();
                    comp.y += hole.getY() - p.getY();
                    for (Pin allP : comp.pins) {
                        allP.snappedTarget = bb.findSnapPin(allP.getX(), allP.getY(), 5);
                    }
                }
                bb.setHighlightedPin(hole);
                return;
            }
        }
        if (applySnap) {
            for (Pin p : comp.pins) {
                p.snappedTarget = null;
            }
        }
        bb.setHighlightedPin(null);
    }

    private void updateBreadboardHighlight(int mx, int my) {
        BreadBoard bb = getBreadBoard();
        if (bb != null) {
            bb.setHighlightedPin(bb.findSnapPin(mx, my, 8));
        }
    }

    private void clearBreadboardHighlight() {
        BreadBoard bb = getBreadBoard();
        if (bb != null) {
            bb.setHighlightedPin(null);
        }
    }

    public void placeComponentOnSelectedHole(CircuitComponant comp) {
        BreadBoard bb = getBreadBoard();
        if (bb != null && bb.getSelectedPin() != null && !comp.pins.isEmpty()) {
            Pin target = bb.getSelectedPin();
            Pin firstPin = comp.pins.get(0);
            comp.x = target.getX() - firstPin.localX;
            comp.y = target.getY() - firstPin.localY;
            snapToBreadboard(comp, true);
        }
        addComponent(comp);
    }

    public void addComponent(CircuitComponant comp) {
        components.add(comp);
        selectedComponent = comp;
        positionInspectorCard();
        runSimulation();
        repaint();
        requestFocusInWindow();
    }

    public void rotateSelected() {
        if (selectedComponent != null) {
            selectedComponent.rotate90();
            snapToBreadboard(selectedComponent, true);
            positionInspectorCard();
            runSimulation();
            repaint();
            requestFocusInWindow();
        }
    }

    public void deleteSelected() {
        if (selectedComponent != null) {
            components.remove(selectedComponent);
            wires.removeIf(w -> selectedComponent.pins.contains(w.startPin) || selectedComponent.pins.contains(w.endPin));
            selectedComponent = null;
            inspectorCard.setVisible(false);
            runSimulation();
            repaint();
            requestFocusInWindow();
        }
    }

    public void setSimulationRunning(boolean running) {
        this.simulationRunning = running;
        statusText = running ? "Simulation Running" : "Simulation Stopped";
        runSimulation();
        repaint();
        requestFocusInWindow();
    }

    public void runSimulation() {
        BreadBoard bb = getBreadBoard();
        if (bb != null) {
            for (CircuitComponant comp : components) {
                if (comp instanceof BreadBoard || comp instanceof DcPowerSupply) continue;
                for (Pin p : comp.pins) {
                    p.snappedTarget = bb.findSnapPin(p.getX(), p.getY(), 6);
                }
            }
        }

        DcPowerSupply psu = findFirstPsu();

        Map<Pin, Double> outputs = new HashMap<>();
        for (int step = 0; step < 24; step++) {
            for (CircuitComponant comp : components)
                for (Pin p : comp.pins) p.reset();
            if (psu != null) psu.applyOutputs(simulationRunning);
            outputs.forEach((p, v) -> { p.voltage = v; p.driven = true; });

            for (int k = 0; k < 20; k++) spread(bb, psu);

            Map<Pin, Double> next = new HashMap<>();
            for (CircuitComponant comp : components) {
                if (comp instanceof BreadBoard || comp instanceof DcPowerSupply) continue;
                comp.evaluate(simulationRunning, psu);
                for (Pin p : comp.outputPins())
                    if (p.driven) next.put(p, p.voltage);
            }
            outputs = next;
        }

        if (psu != null) {
            psu.evaluate(simulationRunning, psu);
        }
    }

    private void spread(BreadBoard bb, DcPowerSupply psu) {
        for (Wire w : wires) w.propagate();
        if (bb != null) bb.propagateInternal();
        for (CircuitComponant comp : components) {
            if (comp instanceof BreadBoard || comp instanceof DcPowerSupply) continue;
            for (Pin p : comp.pins) {
                Pin hole = p.snappedTarget;
                if (hole == null) continue;
                if (hole.driven && !p.driven) {
                    p.voltage = hole.voltage;
                    p.driven = true;
                } else if (p.driven && !hole.driven) {
                    hole.voltage = p.voltage;
                    hole.driven = true;
                }
            }
            if (comp instanceof ResistorModule) comp.evaluate(simulationRunning, psu);
        }
    }

    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(220, 224, 230));
        for (int gx = 20; gx < getWidth(); gx += 20) {
            for (int gy = 20; gy < getHeight() - 24; gy += 20) {
                g2.fillOval(gx, gy, 2, 2);
            }
        }

        for (CircuitComponant comp : components) {
            comp.draw(g2, comp == selectedComponent);
        }

        for (Wire w : wires) {
            w.draw(g2, simulationRunning);
        }

        if (wireStartPin != null && currentMousePoint != null) {
            g2.setColor(selectedWireColor);
            g2.setStroke(new BasicStroke(2.5f));
            Point prev = wireStartPin.getPoint();
            for (Point bp : activeBendPoints) {
                g2.drawLine(prev.x, prev.y, bp.x, bp.y);
                g2.fillOval(bp.x - 3, bp.y - 3, 6, 6);
                prev = bp;
            }
            g2.drawLine(prev.x, prev.y, currentMousePoint.x, currentMousePoint.y);
        }

        g2.setColor(new Color(32, 35, 42));
        g2.fillRect(0, getHeight() - 22, getWidth(), 22);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString(statusText, 12, getHeight() - 7);
    }
}
