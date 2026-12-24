package ru.vsu.cs.cg.task2;

import java.util.ArrayList;
import java.util.List;

public final class ControlPoints {
    public record Point(double x, double y) {}

    private static final double PICK_RADIUS = 10;
    private final List<Point> points = new ArrayList<>();

    public int add(double x, double y) {
        points.add(new Point(x, y));
        return points.size() - 1;
    }

    public void move(int index, double x, double y) {
        points.set(index, new Point(x, y));
    }

    public void clear() {
        points.clear();
    }

    public List<Point> snapshot() {
        return List.copyOf(points);
    }

    public int findPoint(double x, double y) {
        int nearest = -1;
        double best = PICK_RADIUS;
        for (int i = points.size() - 1; i >= 0; i--) {
            Point p = points.get(i);
            double distance = Math.hypot(p.x() - x, p.y() - y);
            if (distance <= best && (nearest == -1 || distance < best)) {
                nearest = i;
                best = distance;
            }
        }
        return nearest;
    }
}
