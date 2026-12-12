package Simulator;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MainApp extends JFrame {
    private static final long serialVersionUID = 1L;
    private final CircuitCanvas canvas = new CircuitCanvas();
    private final List<String> allComponents = List.of(
        
        "74HC08",
        "74HC04",
        "74HC32",
        "LED",
        "Resistor"
        
    );
    private final JPanel cardsPanel = new JPanel(new GridLayout(0, 2, 8, 8));

    public MainApp() {
        setTitle("Digital Logic Simulator");
        setSize(1280, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(buildTopToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(buildRightSidebar(), BorderLayout.EAST);

        canvas.addComponent(new TrainerBoard(20, 20));
        canvas.addComponent(new BreadBoard(235, 165));
        canvas.selectedComponent = null;
        canvas.repaint();
    }

    private JPanel buildTopToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JButton deleteBtn = new JButton("Delete");
        JButton rotateBtn = new JButton("Rotate (R)");

        String[] colorNames = {"Green", "Red", "Blue", "Black", "Yellow"};
        Color[] colors = {
            new Color(45, 165, 65),
            new Color(220, 45, 45),
            new Color(35, 85, 200),
            Color.DARK_GRAY,
            new Color(220, 175, 20)
        };
        JComboBox<String> wireColorBox = new JComboBox<>(colorNames);
        wireColorBox.addActionListener(e -> canvas.selectedWireColor = colors[wireColorBox.getSelectedIndex()]);

        JToggleButton simToggle = new JToggleButton("Start Simulation");
        simToggle.setFont(new Font("SansSerif", Font.BOLD, 12));
        simToggle.addActionListener(e -> {
            boolean on = simToggle.isSelected();
            simToggle.setText(on ? "Stop Simulation" : "Start Simulation");
            canvas.setSimulationRunning(on);
        });

        deleteBtn.addActionListener(e -> canvas.deleteSelected());
        rotateBtn.addActionListener(e -> canvas.rotateSelected());

        bar.add(deleteBtn);
        bar.add(rotateBtn);
        bar.add(new JLabel("Wire:"));
        bar.add(wireColorBox);
        bar.add(Box.createHorizontalStrut(30));
        bar.add(simToggle);
        return bar;
    }

    private JPanel buildRightSidebar() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(245, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JTextField searchField = new JTextField();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
             public void insertUpdate(DocumentEvent e) { refreshCards(searchField.getText()); }
             public void removeUpdate(DocumentEvent e) { refreshCards(searchField.getText()); }
             public void changedUpdate(DocumentEvent e) { refreshCards(searchField.getText()); }
        });

        cardsPanel.setBackground(Color.WHITE);
        refreshCards("");

        panel.add(searchField, BorderLayout.NORTH);
        panel.add(new JScrollPane(cardsPanel), BorderLayout.CENTER);
        return panel;
    }

    private void refreshCards(String query) {
        cardsPanel.removeAll();
        String q = query == null ? "" : query.trim().toLowerCase();
        List<String> filtered = new ArrayList<>();
        for (String name : allComponents) {
            if (name.toLowerCase().contains(q)) filtered.add(name);
        }

        for (String name : filtered) {
            JPanel card = new JPanel(new BorderLayout(4, 4));
            card.setBackground(new Color(250, 251, 253));
            card.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1));
            card.setPreferredSize(new Dimension(95, 86));

            JLabel iconLbl = new JLabel(name, SwingConstants.CENTER);
            iconLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            card.add(iconLbl, BorderLayout.CENTER);

            card.addMouseListener(new MouseAdapter() {
                
                public void mouseClicked(MouseEvent e) {
                    spawnComponent(name);
                }
            });
            cardsPanel.add(card);
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void spawnComponent(String name) {
        int x = 260;
        int y = 350;
        switch (name) {
            case "Power Supply":
                canvas.addComponent(new DcPowerSupply(30, 240));
                break;
            case "74HC08":
                canvas.addComponent(new IC7408(x, y));
                break;
            case "74HC04":
                canvas.addComponent(new IC7404(x + 140, y));
                break;
            case "74HC32":
                canvas.addComponent(new IC7432(x + 280, y));
                break;
            case "LED":
                canvas.addComponent(new LEDModule(x + 160, y));
                break;
            case "Resistor":
                canvas.addComponent(new ResistorModule(x + 120, y));
                break;
           
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
