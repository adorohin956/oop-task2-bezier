package ru.vsu.cs.cg.task2;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.vsu.cs.cg.task2.ControlPoints.Point;
import static org.junit.jupiter.api.Assertions.*;

class BezierCurveTest {
    private final ControlPoints points = new ControlPoints();
    private final BezierCurve bezier = new BezierCurve(points);

    @Test void noPointsAndOnePoint() {
        assertThrows(IllegalStateException.class, () -> bezier.calculate(.5));
        assertEquals(List.of(), bezier.sample(10));
        points.add(4, 9);
        assertEquals(new Point(4, 9), bezier.calculate(.75));
        assertEquals(List.of(new Point(4, 9)), bezier.sample(10));
    }

    @Test void twoPointsGiveLine() {
        points.add(0, 2);
        points.add(8, 10);
        assertEquals(new Point(2, 4), bezier.calculate(.25));
    }

    @Test void quadraticHasCorrectEndpointsAndMiddle() {
        points.add(0, 0);
        points.add(4, 8);
        points.add(8, 0);
        assertEquals(new Point(0, 0), bezier.calculate(0));
        assertEquals(new Point(4, 4), bezier.calculate(.5));
        assertEquals(new Point(8, 0), bezier.calculate(1));
    }

    @Test void sampledCurveUsesUpdatedPointsAndAllowsVerticalSegments() {
        points.add(0, 0);
        points.add(0, 8);
        assertEquals(new Point(0, 4), bezier.calculate(.5));
        points.add(8, 8);
        points.add(8, 0);
        List<Point> samples = bezier.sample(1000);
        assertEquals(1001, samples.size());
        assertEquals(new Point(0, 0), samples.get(0));
        assertEquals(new Point(4, 6), samples.get(500));
        assertEquals(new Point(8, 0), samples.get(1000));
        points.move(1, 0, 16);
        assertEquals(new Point(4, 9), bezier.calculate(.5));
        assertEquals(new Point(4, 6), samples.get(500));
    }

    @Test void invalidParametersAreRejected() {
        points.add(0, 0);
        assertThrows(IllegalArgumentException.class, () -> bezier.calculate(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> bezier.calculate(-.1));
        assertThrows(IllegalArgumentException.class, () -> bezier.calculate(1.1));
        assertThrows(IllegalArgumentException.class, () -> bezier.sample(0));
    }

    @Test void pointPickingUsesRadiusClosestAndNewestWhenTied() {
        assertEquals(-1, points.findPoint(0, 0));
        points.add(0, 0);
        points.add(8, 0);
        assertEquals(0, points.findPoint(1, 0));
        assertEquals(1, points.findPoint(4, 0));
        assertEquals(1, points.findPoint(18, 0));
        assertEquals(-1, points.findPoint(19, 0));
    }

    @Test void snapshotDoesNotExposeMutableState() {
        points.add(1, 2);
        List<Point> snapshot = points.snapshot();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        points.move(0, 3, 4);
        assertEquals(List.of(new Point(1, 2)), snapshot);
        assertEquals(List.of(new Point(3, 4)), points.snapshot());
        points.clear();
        assertTrue(points.snapshot().isEmpty());
    }

    @Test void curveCanHaveTwoDifferentYValuesAtTheSameX() {
        points.add(0, 0);
        points.add(8, 0);
        points.add(8, 12);
        points.add(0, 12);
        assertEquals(new Point(4.5, 1.875), bezier.calculate(.25));
        assertEquals(new Point(4.5, 10.125), bezier.calculate(.75));
    }

    @Test void repeatedControlPointsAreAllowed() {
        points.add(3, -7);
        points.add(3, -7);
        points.add(3, -7);
        Point same = new Point(3, -7);
        assertEquals(List.of(same, same, same, same, same), bezier.sample(4));
    }

    @Test void samplingIncludesEndpointsAtEqualParameterSteps() {
        points.add(2, 0);
        points.add(2, 8);
        points.add(2, 0);
        assertEquals(List.of(new Point(2, 0), new Point(2, 3), new Point(2, 4),
                new Point(2, 3), new Point(2, 0)), bezier.sample(4));
        assertEquals(List.of(new Point(2, 0), new Point(2, 0)), bezier.sample(1));
    }

    @Test void samplingDoesNotExposeAMutableCollection() {
        points.add(0, 0);
        points.add(8, 8);
        List<Point> samples = bezier.sample(2);
        assertThrows(UnsupportedOperationException.class, () -> samples.set(0, new Point(1, 1)));
        points.clear();
        assertTrue(bezier.sample(2).isEmpty());
        assertEquals(List.of(new Point(0, 0), new Point(4, 4), new Point(8, 8)), samples);
    }

    @Test void infinitiesAndNegativeSamplingStepsAreRejected() {
        points.add(1, 1);
        assertThrows(IllegalArgumentException.class, () -> bezier.calculate(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> bezier.calculate(Double.NEGATIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> bezier.sample(-1));
    }
}
