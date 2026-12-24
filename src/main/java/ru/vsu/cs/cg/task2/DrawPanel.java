package ru.vsu.cs.cg.task2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class DrawPanel extends JPanel {
    private final ControlPoints points;
    private final List<Drawable> layers;
    private int selectedPoint = -1;

    public DrawPanel(int width, int height, ControlPoints points, List<Drawable> layers) {
        this.points = points;
        this.layers = List.copyOf(layers);
        setPreferredSize(new Dimension(width, height));
        setBackground(Color.WHITE);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    selectedPoint = points.findPoint(e.getX(), e.getY());
                    if (selectedPoint == -1) {
                        selectedPoint = points.add(e.getX(), e.getY());
                    }
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (selectedPoint != -1) {
                    points.move(selectedPoint, e.getX(), e.getY());
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                selectedPoint = -1;
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("SPACE"), "clear");
        getActionMap().put("clear", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                points.clear();
                selectedPoint = -1;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics gr) {
        super.paintComponent(gr);
        for (Drawable layer : layers) {
            Graphics2D g = (Graphics2D) gr.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                layer.draw(g);
            } finally {
                g.dispose();
            }
        }
    }
}
