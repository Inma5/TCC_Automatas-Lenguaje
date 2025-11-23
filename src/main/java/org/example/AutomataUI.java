package org.example;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.QuadCurve2D;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import javax.swing.Timer;

public class AutomataUI extends JFrame {

    private final AutomataMedico automata;
    private final Map<Sintoma, JCheckBox> symptomCheckBoxes;
    private final JButton btnPlay;
    private final JLabel resultLabel;
    private final JLabel statusLabel;
    private final JTextArea traceArea;
    private final JProgressBar progressBar;
    private final DiagramPanel diagramPanel;

    private List<Transicion> currentTrace = Collections.emptyList();
    private int stepIndex = 0;
    private Timer playTimer;

    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color ERROR_COLOR = new Color(231, 76, 60);
    private static final Color NEUTRAL_COLOR = new Color(52, 73, 94);
    private static final Color BACKGROUND = new Color(248, 249, 250);
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(220, 223, 230);

    public AutomataUI() {
        this.automata = new AutomataMedico();
        this.symptomCheckBoxes = new EnumMap<>(Sintoma.class);

        setTitle("Sistema de Diagnóstico Médico - Autómata");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        this.traceArea = new JTextArea();
        this.progressBar = new JProgressBar();
        this.btnPlay = createStyledButton("Reproducir", SUCCESS_COLOR);
        
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel leftPanel = createLeftPanel();
        mainPanel.add(leftPanel, BorderLayout.WEST);

        diagramPanel = new DiagramPanel(automata);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(PANEL_BG);
        centerPanel.setBorder(createStyledBorder("Diagrama del Autómata"));
        centerPanel.add(diagramPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        this.resultLabel = new JLabel("Esperando entrada de síntomas...", SwingConstants.CENTER);
        this.statusLabel = new JLabel("", SwingConstants.CENTER);
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PANEL_BG);
        panel.setBorder(createStyledBorder("Control de Simulación"));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttonPanel.setBackground(PANEL_BG);

        JButton btnProbar = createStyledButton("Analizar", PRIMARY_COLOR);
        JButton btnStep = createStyledButton("Siguiente Paso", new Color(155, 89, 182));

        buttonPanel.add(btnProbar);
        buttonPanel.add(btnStep);
        buttonPanel.add(btnPlay);
        panel.add(buttonPanel, BorderLayout.CENTER);

        progressBar.setStringPainted(true);
        progressBar.setForeground(PRIMARY_COLOR);
        progressBar.setBorder(new EmptyBorder(5, 0, 0, 0));
        panel.add(progressBar, BorderLayout.SOUTH);

        btnProbar.addActionListener(_ -> analizarSintomas());
        btnStep.addActionListener(_ -> siguientePaso());
        btnPlay.addActionListener(_ -> reproducirAnimacion());

        return panel;
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 15));
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBackground(BACKGROUND);

        JPanel sintomasPanel = new JPanel(new BorderLayout());
        sintomasPanel.setBackground(PANEL_BG);
        sintomasPanel.setBorder(createStyledBorder("Selección de Síntomas"));

        JPanel checkPanel = new JPanel();
        checkPanel.setLayout(new BoxLayout(checkPanel, BoxLayout.Y_AXIS));
        checkPanel.setBackground(PANEL_BG);
        checkPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        for (Sintoma s : Sintoma.values()) {
            JCheckBox checkBox = new JCheckBox(s.toString());
            checkBox.setBackground(PANEL_BG);
            checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            symptomCheckBoxes.put(s, checkBox);
            checkPanel.add(checkBox);
        }
        
        JScrollPane sintomasScroll = new JScrollPane(checkPanel);
        sintomasScroll.setBorder(null);
        sintomasPanel.add(sintomasScroll, BorderLayout.CENTER);

        JPanel tracePanel = new JPanel(new BorderLayout());
        tracePanel.setBackground(PANEL_BG);
        tracePanel.setBorder(createStyledBorder("Historial de Transiciones"));

        traceArea.setEditable(false);
        traceArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        traceArea.setMargin(new Insets(10, 10, 10, 10));
        traceArea.setBackground(new Color(252, 252, 252));
        JScrollPane traceScroll = new JScrollPane(traceArea);
        traceScroll.setBorder(null);
        tracePanel.add(traceScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, sintomasPanel, tracePanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PANEL_BG);
        panel.setBorder(createStyledBorder("Resultado del Análisis"));

        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setForeground(new Color(100, 100, 100));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(120, 120, 120));

        JPanel labelPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        labelPanel.setBackground(PANEL_BG);
        labelPanel.add(resultLabel);
        labelPanel.add(statusLabel);

        panel.add(labelPanel, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(0, 90));
        return panel;
    }

    private void analizarSintomas() {
        if (playTimer != null && playTimer.isRunning()) playTimer.stop();

        List<Sintoma> lista = symptomCheckBoxes.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor seleccione al menos un síntoma.",
                    "Selección vacía",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        ProcessResult r = automata.procesarSintomas(lista);
        currentTrace = r.getTrace();
        stepIndex = 0;

        progressBar.setValue(0);
        progressBar.setMaximum(currentTrace.size());

        diagramPanel.highlight(null);
        traceArea.setText(currentTrace.stream()
                .map(t -> "→ " + t.toString())
                .collect(Collectors.joining("\n")));

        mostrarResultado(r);
    }

    private void siguientePaso() {
        if (currentTrace.isEmpty()) {
            statusLabel.setText("No hay secuencia para analizar. Haga clic en 'Analizar'.");
            return;
        }
        if (stepIndex >= currentTrace.size()) {
            statusLabel.setText("Análisis completado.");
            return;
        }

        Transicion t = currentTrace.get(stepIndex++);
        diagramPanel.highlight(t.hacia());
        progressBar.setValue(stepIndex);
        statusLabel.setText(String.format("Paso %d de %d: %s", stepIndex, currentTrace.size(), t.simbolo()));
    }

    private void reproducirAnimacion() {
        if (currentTrace.isEmpty()) return;

        if (playTimer != null && playTimer.isRunning()) {
            playTimer.stop();
            btnPlay.setText("Reproducir");
            btnPlay.setBackground(SUCCESS_COLOR);
        } else {
            btnPlay.setText("Detener");
            btnPlay.setBackground(ERROR_COLOR);
            stepIndex = 0;
            progressBar.setValue(0);
            diagramPanel.highlight(automata.getEstadoInicial());

            playTimer = new Timer(800, _ -> {
                if (stepIndex >= currentTrace.size()) {
                    playTimer.stop();
                    btnPlay.setText("Reproducir");
                    btnPlay.setBackground(SUCCESS_COLOR);
                    statusLabel.setText("Reproducción completada.");
                    if (!currentTrace.isEmpty()) {
                        mostrarResultado(new ProcessResult(currentTrace.getLast().hacia(), currentTrace));
                    }
                    return;
                }
                Transicion t = currentTrace.get(stepIndex++);
                diagramPanel.highlight(t.hacia());
                progressBar.setValue(stepIndex);
                statusLabel.setText(String.format("Transición: %s → %s", t.desde(), t.hacia()));
            });
            playTimer.start();
        }
    }

    private void mostrarResultado(ProcessResult r) {
        Estado finalEstado = r.getEstadoFinal();
        if (finalEstado.esFinal()) {
            resultLabel.setText("✓ DIAGNÓSTICO ACEPTADO: " + finalEstado);
            resultLabel.setForeground(SUCCESS_COLOR);
            statusLabel.setText("El paciente requiere atención médica.");
        } else {
            resultLabel.setText("DIAGNÓSTICO PRELIMINAR: " + finalEstado);
            resultLabel.setForeground(NEUTRAL_COLOR);
            statusLabel.setText("Se necesitan más síntomas para un diagnóstico concluyente.");
        }
        diagramPanel.highlight(finalEstado);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 36));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(bgColor.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(bgColor); }
        });
        return button;
    }

    private Border createStyledBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        title, TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), new Color(80, 80, 80)),
                new EmptyBorder(10, 10, 10, 10));
    }

    private static class DiagramPanel extends JPanel {
        private final AutomataMedico automata;
        private final Map<Estado, Point> positions = new EnumMap<>(Estado.class);
        private Estado highlighted;
        private static final int NODE_RADIUS = 45;

        public DiagramPanel(AutomataMedico automata) {
            this.automata = automata;
            setBackground(PANEL_BG);
            positions.put(Estado.INICIO, new Point(150, 100));
            positions.put(Estado.VIRAL_LEVE, new Point(400, 100));
            positions.put(Estado.GRIPA, new Point(650, 100));
            positions.put(Estado.ALERTA_RESP, new Point(525, 280));
            positions.put(Estado.CRITICO, new Point(750, 280));
            positions.put(Estado.ERROR, new Point(150, 280));
        }

        public void highlight(Estado e) {
            this.highlighted = e;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            drawAllTransitions(g);
            for (Estado e : Estado.values()) {
                if(positions.containsKey(e)) drawState(g, e);
            }
        }

        private void drawState(Graphics2D g, Estado estado) {
            Point p = positions.get(estado);
            boolean isHighlighted = estado.equals(highlighted);
            
            g.setColor(new Color(0, 0, 0, 30));
            g.fillOval(p.x - NODE_RADIUS + 3, p.y - NODE_RADIUS + 3, NODE_RADIUS * 2, NODE_RADIUS * 2);

            if (isHighlighted) g.setColor(PRIMARY_COLOR.brighter());
            else if (estado.esFinal()) g.setColor(SUCCESS_COLOR.brighter());
            else if (estado == Estado.ERROR) g.setColor(ERROR_COLOR.brighter());
            else g.setColor(PANEL_BG);
            g.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

            g.setStroke(new BasicStroke(isHighlighted ? 3f : 2f));
            g.setColor(isHighlighted ? PRIMARY_COLOR : (estado.esFinal() ? SUCCESS_COLOR : NEUTRAL_COLOR.darker()));
            g.drawOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
            
            if(estado.esFinal()) g.drawOval(p.x - NODE_RADIUS + 5, p.y - NODE_RADIUS + 5, (NODE_RADIUS-5)*2, (NODE_RADIUS-5)*2);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String[] lines = estado.toString().replace("_", " ").split(" ");
            int y_offset = p.y - (lines.length-1)*7;
            for(String line : lines) {
                int w = g.getFontMetrics().stringWidth(line);
                g.drawString(line, p.x - w / 2, y_offset);
                y_offset += 15;
            }
        }

        private void drawAllTransitions(Graphics2D g) {
            Map<String, List<Sintoma>> transitionGroups = new HashMap<>();
            for(Transicion t : automata.getTransicionesParaDiagrama()){
                String key = t.desde().name() + "->" + t.hacia().name();
                transitionGroups.computeIfAbsent(key, k -> new ArrayList<>()).add(t.simbolo());
            }

            for(Map.Entry<String, List<Sintoma>> entry : transitionGroups.entrySet()){
                String[] parts = entry.getKey().split("->");
                Estado from = Estado.valueOf(parts[0]);
                Estado to = Estado.valueOf(parts[1]);
                String label = entry.getValue().stream().map(Sintoma::toString).collect(Collectors.joining("/"));
                drawTransition(g, from, to, label);
            }
        }

        private void drawTransition(Graphics2D g, Estado from, Estado to, String label) {
            Point a = positions.get(from);
            Point b = positions.get(to);
            if (a == null || b == null) return;

            boolean curved = (Math.abs(a.y - b.y) < 20 && a.x > b.x);
            
            if (curved) drawCurvedArrow(g, a, b, label);
            else drawStraightArrow(g, a, b, label);
        }

        private void drawStraightArrow(Graphics2D g, Point a, Point b, String label) {
            double angle = Math.atan2(b.y - a.y, b.x - a.x);
            Point p1 = getPointOnCircle(a, angle);
            Point p2 = getPointOnCircle(b, angle + Math.PI);
            g.setColor(NEUTRAL_COLOR);
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(p1.x, p1.y, p2.x, p2.y);
            drawArrowHead(g, p2, angle);
            drawLabel(g, label, (p1.x + p2.x) / 2, (p1.y + p2.y) / 2 - 8);
        }

        private void drawCurvedArrow(Graphics2D g, Point a, Point b, String label) {
            QuadCurve2D curve = new QuadCurve2D.Float();
            int ctrlX = (a.x + b.x) / 2;
            int ctrlY = Math.min(a.y, b.y) - 60;
            curve.setCurve(a.x, a.y, ctrlX, ctrlY, b.x, b.y);
            g.setColor(NEUTRAL_COLOR);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(curve);
            
            double t = 0.95;
            double x = (1-t)*(1-t)*a.x + 2*(1-t)*t*ctrlX + t*t*b.x;
            double y = (1-t)*(1-t)*a.y + 2*(1-t)*t*ctrlY + t*t*b.y;
            double angle = Math.atan2(y - ( (1-0.9)*(1-0.9)*a.y + 2*(1-0.9)*0.9*ctrlY + 0.9*0.9*b.y ), x - ( (1-0.9)*(1-0.9)*a.x + 2*(1-0.9)*0.9*ctrlX + 0.9*0.9*b.x ));
            drawArrowHead(g, new Point((int)x, (int)y), angle);

            drawLabel(g, label, ctrlX, ctrlY);
        }

        private Point getPointOnCircle(Point center, double angle) {
            return new Point(
                (int) (center.x + NODE_RADIUS * Math.cos(angle)),
                (int) (center.y + NODE_RADIUS * Math.sin(angle))
            );
        }

        private void drawArrowHead(Graphics2D g, Point p, double angle) {
            int size = 10;
            Polygon arrow = new Polygon();
            arrow.addPoint(p.x, p.y);
            arrow.addPoint((int)(p.x - size * Math.cos(angle - Math.PI/6)), (int)(p.y - size * Math.sin(angle - Math.PI/6)));
            arrow.addPoint((int)(p.x - size * Math.cos(angle + Math.PI/6)), (int)(p.y - size * Math.sin(angle + Math.PI/6)));
            g.fill(arrow);
        }

        private void drawLabel(Graphics2D g, String label, int x, int y) {
            g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(label);
            g.setColor(new Color(255, 255, 255, 220));
            g.fillRoundRect(x - w/2 - 4, y - fm.getAscent(), w + 8, fm.getHeight() + 2, 8, 8);
            g.setColor(NEUTRAL_COLOR);
            g.drawString(label, x - w/2, y + fm.getDescent() - 2);
        }
    }
}