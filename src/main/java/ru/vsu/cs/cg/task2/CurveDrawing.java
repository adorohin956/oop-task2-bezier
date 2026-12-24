package ru.vsu.cs.cg.task2;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.List;
import ru.vsu.cs.cg.task2.ControlPoints.Point;

final class CurveDrawing {
    private static final int STEPS = 1000;
    private static final int RADIUS = 5;
    private static final Color BLUE = new Color(35, 105, 210);
    private static final Color ORANGE = new Color(225, 135, 40);
    private static final Color GREY = new Color(170, 178, 190);
    private static final Color LABEL = new Color(60, 65, 75);
    private static final BasicStroke DASHED = new BasicStroke(1f, BasicStroke.CAP_BUTT,
            BasicStroke.JOIN_MITER, 10f, new float[]{5f, 5f}, 0f);
    private static final BasicStroke SOLID = new BasicStroke(2.5f, BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private final ControlPoints controls;
    private final CurveSampler curve;

    CurveDrawing(ControlPoints controls, CurveSampler curve) {
        this.controls = controls;
        this.curve = curve;
    }

    void drawPolygon(Graphics2D g) {
        g.setColor(GREY);
        g.setStroke(DASHED);
        List<Point> points = controls.snapshot();
        for (int i = 1; i < points.size(); i++) {
            Point a = points.get(i - 1);
            Point b = points.get(i);
            g.draw(new Line2D.Double(a.x(), a.y(), b.x(), b.y()));
        }
    }

    void drawCurve(Graphics2D g) {
        List<Point> points = curve.sample(STEPS);
        if (points.size() < 2) {
            return;
        }
        Path2D.Double path = new Path2D.Double();
        path.moveTo(points.get(0).x(), points.get(0).y());
        for (int i = 1; i < points.size(); i++) {
            Point point = points.get(i);
            path.lineTo(point.x(), point.y());
        }
        g.setColor(BLUE);
        g.setStroke(SOLID);
        g.draw(path);
    }

    void drawPoints(Graphics2D g) {
        g.setFont(LABEL_FONT);
        List<Point> points = controls.snapshot();
        for (int i = 0; i < points.size(); i++) {
            int x = (int) Math.round(points.get(i).x());
            int y = (int) Math.round(points.get(i).y());
            g.setColor(i == 0 || i == points.size() - 1 ? BLUE : ORANGE);
            g.fillOval(x - RADIUS, y - RADIUS, 2 * RADIUS, 2 * RADIUS);
            g.setColor(LABEL);
            g.drawString("P" + i, x + 9, y - 9);
        }
    }
}
