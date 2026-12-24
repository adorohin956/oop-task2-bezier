package ru.vsu.cs.cg.task2;

import java.util.List;
import ru.vsu.cs.cg.task2.ControlPoints.Point;

/** Возвращает упорядоченные точки, которые отрисовщик соединит отрезками. */
@FunctionalInterface
public interface CurveSampler {
    /**
     * При двух и более управляющих точках возвращает steps + 1 точек
     * при параметрах t = 0, 1/steps, ..., 1; иначе возвращает 0 или 1 точку.
     * Параметр steps должен быть положительным.
     */
    List<Point> sample(int steps);
}
