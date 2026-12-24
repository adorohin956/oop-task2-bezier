package ru.vsu.cs.cg.task2;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    public MainWindow(DrawPanel panel) {
        add(panel, BorderLayout.CENTER);

        JLabel hint = new JLabel(
                "ЛКМ — добавить точку   |   Перетаскивание — переместить   |   Пробел — очистить",
                SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(hint, BorderLayout.SOUTH);

        setTitle("Task 2 — Кривые Безье");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}
