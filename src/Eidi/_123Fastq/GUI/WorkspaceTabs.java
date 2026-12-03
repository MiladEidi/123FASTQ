package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

final class WorkspaceTabs extends BasicTabbedPaneUI {
    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabInsets = new Insets(3, 10, 4, 8);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        tabAreaInsets = new Insets(7, 12, 0, 12);
        contentBorderInsets = new Insets(1, 0, 0, 0);
    }

    @Override
    protected void paintTabBackground(Graphics graphics, int placement, int index, int x, int y,
            int width, int height, boolean selected) {
        Graphics2D g = antialias(graphics);
        boolean hover = index == getRolloverTab();
        g.setColor(selected ? SURFACE : hover ? ACCENT_SOFT : CANVAS);
        g.fillRoundRect(x, y, width - 2, height, 9, 9);
        if (selected) {
            g.setColor(ACCENT);
            g.fillRoundRect(x + 8, y + height - 3, width - 18, 3, 3, 3);
        }
        g.dispose();
    }

    @Override
    protected void paintTabBorder(Graphics g, int placement, int index, int x, int y,
            int width, int height, boolean selected) {
        // Tab backgrounds and the active underline mark the tab bounds.
    }

    @Override
    protected void paintContentBorder(Graphics g, int placement, int selectedIndex) {
        int y = calculateTabAreaHeight(placement, runCount, maxTabHeight);
        g.setColor(LINE);
        g.drawLine(0, y, tabPane.getWidth(), y);
    }
}
