package ru.vsu.cs.cg.task2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.List;
import ru.vsu.cs.cg.task2.ControlPoints.Point;

/** Пример нового слоя: точка кривой при t = 0.5. */
final class MidpointMarker implements Drawable {
    private static final Color MARKER_COLOR = new Color(170, 45, 130);
    private final CurveSampler curve;

    MidpointMarker(CurveSampler curve) {
        this.curve = curve;
    }

    @Override
    public void draw(Graphics2D graphics) {
        List<Point> samples = curve.sample(2);
        // Для пустого набора или одной точки кривая не рисуется.
        if (samples.size() < 3) {
            return;
        }
        Point middle = samples.get(1);
        graphics.setColor(MARKER_COLOR);
        graphics.fill(new Ellipse2D.Double(middle.x() - 4, middle.y() - 4, 8, 8));
        graphics.drawString("t = 0.5", (float) middle.x() + 8, (float) middle.y() - 8);
    }
}
