package ru.vsu.cs.cg.task2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.stream.IntStream;
import ru.vsu.cs.cg.task2.ControlPoints.Point;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DrawPanelTest {
    private static final Color BLUE = new Color(35, 105, 210);
    private static final Color ORANGE = new Color(225, 135, 40);

    @Test void addDragAndSpaceClearUsingRealPanelFromMain() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DrawPanel panel = Main.createPanel();
            panel.setSize(180, 130);
            expect(panel, 80, 60, Color.WHITE);
            click(panel, 20, 100, MouseEvent.BUTTON1);
            click(panel, 80, 20, MouseEvent.BUTTON1);
            click(panel, 140, 100, MouseEvent.BUTTON1);
            click(panel, 160, 20, MouseEvent.BUTTON3);
            expect(panel, 160, 20, Color.WHITE);
            expect(panel, 20, 100, BLUE);
            expect(panel, 80, 20, ORANGE);
            expect(panel, 80, 60, BLUE);

            mouse(panel, MouseEvent.MOUSE_PRESSED, 80, 20, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, 80, 60, MouseEvent.NOBUTTON, InputEvent.BUTTON1_DOWN_MASK);
            mouse(panel, MouseEvent.MOUSE_RELEASED, 80, 60, MouseEvent.BUTTON1, 0);
            expect(panel, 80, 20, Color.WHITE);
            expect(panel, 80, 60, ORANGE);
            expect(panel, 80, 80, BLUE);

            Object key = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke("SPACE"));
            assertNotNull(key);
            panel.getActionMap().get(key).actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, "clear"));
            expect(panel, 20, 100, Color.WHITE);
            expect(panel, 80, 60, Color.WHITE);
            expect(panel, 80, 80, Color.WHITE);
        });
    }

    @Test void layersAreOrderedAndGraphicsChangesDoNotLeak() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Drawable first = g -> { g.setColor(Color.RED); g.fillRect(0, 0, 15, 15); g.setClip(0, 0, 1, 1); };
            Drawable next = g -> { g.setColor(Color.BLUE); g.fillRect(8, 8, 15, 15); };
            DrawPanel panel = new DrawPanel(30, 30, new ControlPoints(), List.of(first, next));
            panel.setSize(30, 30);
            expect(panel, 5, 5, Color.RED);
            expect(panel, 10, 10, Color.BLUE);
            expect(panel, 25, 25, Color.WHITE);
        });
    }


    @Test void optionalLayerIsAddedInMainAndFollowsTheCurveWithoutChangingThePanel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Color marker = new Color(170, 45, 130);
            DrawPanel standard = Main.createPanel();
            DrawPanel extended = Main.createPanel(true);
            for (DrawPanel panel : List.of(standard, extended)) {
                panel.setSize(180, 130);
                expect(panel, 80, 60, Color.WHITE);
                click(panel, 20, 100, MouseEvent.BUTTON1);
                expect(panel, 80, 60, Color.WHITE);
                click(panel, 80, 20, MouseEvent.BUTTON1);
                click(panel, 140, 100, MouseEvent.BUTTON1);
            }
            expect(standard, 80, 60, BLUE);
            expect(extended, 80, 60, marker);
            mouse(extended, MouseEvent.MOUSE_PRESSED, 80, 20, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
            mouse(extended, MouseEvent.MOUSE_DRAGGED, 80, 60, MouseEvent.NOBUTTON, InputEvent.BUTTON1_DOWN_MASK);
            expect(extended, 80, 80, marker);
            expect(extended, 80, 60, ORANGE);
            clear(extended);
            expect(extended, 80, 80, Color.WHITE);
        });
    }

    @Test void curveRendererUsesAnySamplerThroughItsInterface() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ControlPoints points = new ControlPoints();
            points.add(15, 15);
            points.add(125, 15);
            CurveSampler straightLineAtY60 = steps -> {
                assertEquals(1000, steps);
                return IntStream.rangeClosed(0, steps)
                        .mapToObj(i -> new Point(15 + 110.0 * i / steps, 60))
                        .toList();
            };
            CurveDrawing drawing = new CurveDrawing(points, straightLineAtY60);
            DrawPanel panel = new DrawPanel(145, 95, points, List.of(drawing::drawCurve));
            panel.setSize(145, 95);
            expect(panel, 70, 60, BLUE);
            expect(panel, 70, 15, Color.WHITE);
        });
    }

    @Test void pressingNearAPointDoesNotDuplicateItAndReleaseEndsTheDrag() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ControlPoints points = new ControlPoints();
            DrawPanel panel = new DrawPanel(180, 130, points, List.of());
            click(panel, 20, 20, MouseEvent.BUTTON1);
            mouse(panel, MouseEvent.MOUSE_PRESSED, 27, 21, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, 50, 60, MouseEvent.NOBUTTON, InputEvent.BUTTON1_DOWN_MASK);
            mouse(panel, MouseEvent.MOUSE_RELEASED, 50, 60, MouseEvent.BUTTON1, 0);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, 75, 80, MouseEvent.NOBUTTON, 0);
            assertEquals(List.of(new Point(50, 60)), points.snapshot());
        });
    }

    @Test void clearingDuringDragResetsSelectionAndAllowsFreshClick() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ControlPoints points = new ControlPoints();
            DrawPanel panel = new DrawPanel(180, 130, points, List.of());
            mouse(panel, MouseEvent.MOUSE_PRESSED, 45, 55, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
            clear(panel);
            mouse(panel, MouseEvent.MOUSE_DRAGGED, 100, 100, MouseEvent.NOBUTTON, InputEvent.BUTTON1_DOWN_MASK);
            assertTrue(points.snapshot().isEmpty());
            click(panel, 70, 40, MouseEvent.BUTTON1);
            assertEquals(List.of(new Point(70, 40)), points.snapshot());
        });
    }

    private static void clear(DrawPanel panel) {
        Object key = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke("SPACE"));
        assertNotNull(key);
        panel.getActionMap().get(key).actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, "clear"));
    }

    private static void click(DrawPanel panel, int x, int y, int button) {
        int modifiers = button == MouseEvent.BUTTON1 ? InputEvent.BUTTON1_DOWN_MASK : InputEvent.BUTTON3_DOWN_MASK;
        mouse(panel, MouseEvent.MOUSE_PRESSED, x, y, button, modifiers);
        mouse(panel, MouseEvent.MOUSE_RELEASED, x, y, button, 0);
    }

    private static void mouse(DrawPanel panel, int id, int x, int y, int button, int modifiers) {
        panel.dispatchEvent(new MouseEvent(panel, id, 100, modifiers, x, y, 1, false, button));
    }

    private static void expect(DrawPanel panel, int x, int y, Color expected) {
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try { panel.paint(g); } finally { g.dispose(); }
        assertEquals(expected.getRGB(), image.getRGB(x, y), "Пиксель (" + x + ", " + y + ")");
    }
}
