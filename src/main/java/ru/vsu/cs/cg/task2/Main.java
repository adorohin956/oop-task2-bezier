package ru.vsu.cs.cg.task2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;

public final class Main {
    public static void main(String[] args) {
        boolean showMidpoint = Arrays.asList(args).contains("--midpoint");
        SwingUtilities.invokeLater(() -> new MainWindow(createPanel(showMidpoint)).setVisible(true));
    }

    static DrawPanel createPanel() {
        return createPanel(false);
    }

    static DrawPanel createPanel(boolean showMidpoint) {
        ControlPoints points = new ControlPoints();
        CurveSampler curve = new BezierCurve(points);
        CurveDrawing drawing = new CurveDrawing(points, curve);
        List<Drawable> layers = new ArrayList<>();
        layers.add(drawing::drawPolygon);
        layers.add(drawing::drawCurve);
        if (showMidpoint) {
            layers.add(new MidpointMarker(curve));
        }
        layers.add(drawing::drawPoints);
        return new DrawPanel(1000, 600, points, layers);
    }
}
