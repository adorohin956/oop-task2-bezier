package ru.vsu.cs.cg.task2;

import java.util.ArrayList;
import java.util.List;
import ru.vsu.cs.cg.task2.ControlPoints.Point;

public final class BezierCurve implements CurveSampler {
    private final ControlPoints controls;

    public BezierCurve(ControlPoints controls) {
        this.controls = controls;
    }

    public Point calculate(double t) {
        if (!Double.isFinite(t) || t < 0 || t > 1) {
            throw new IllegalArgumentException("Параметр t должен быть от 0 до 1");
        }
        List<Point> points = controls.snapshot();
        if (points.isEmpty()) {
            throw new IllegalStateException("Нет управляющих точек");
        }
        return evaluate(points, t, new double[points.size()], new double[points.size()]);
    }

    @Override
    public List<Point> sample(int steps) {
        if (steps < 1) {
            throw new IllegalArgumentException("Нужен хотя бы один шаг");
        }
        List<Point> points = controls.snapshot();
        if (points.size() < 2) {
            return points;
        }
        // Эти рабочие массивы используются для всех t одного кадра.
        double[] x = new double[points.size()];
        double[] y = new double[points.size()];
        List<Point> samples = new ArrayList<>();
        samples.add(points.get(0));
        for (int i = 1; i < steps; i++) {
            samples.add(evaluate(points, (double) i / steps, x, y));
        }
        samples.add(points.get(points.size() - 1));
        return List.copyOf(samples);
    }

    private static Point evaluate(List<Point> points, double t, double[] x, double[] y) {
        for (int i = 0; i < points.size(); i++) {
            x[i] = points.get(i).x();
            y[i] = points.get(i).y();
        }
        // На каждом уровне де Кастельжо остаётся на одну точку меньше.
        double rest = 1 - t;
        for (int size = points.size() - 1; size > 0; size--) {
            for (int i = 0; i < size; i++) {
                x[i] = rest * x[i] + t * x[i + 1];
                y[i] = rest * y[i] + t * y[i + 1];
            }
        }
        return new Point(x[0], y[0]);
    }
}
