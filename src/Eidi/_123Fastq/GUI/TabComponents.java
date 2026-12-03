package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.App123Fastq.*;
import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.plaf.basic.BasicButtonUI;

public class TabComponents extends JPanel {
    public TabComponents(JTabbedPane tabPane, MyJPanel taskPanel, TaskQueue queue) {
        super(new FlowLayout(FlowLayout.LEFT, 5, 0));
        setOpaque(false);
        JLabel title = new JLabel() {
            @Override
            public String getText() {
                int index = tabPane.indexOfTabComponent(TabComponents.this);
                if (index < 0) {
                    return "";
                }
                String tabTitle = tabPane.getTitleAt(index);
                WorkspaceHome.Tool tool = WorkspaceHome.Tool.forTab(tabTitle);
                return tool == null ? tabTitle : tool.title + tabTitle.substring(tool.tabPrefix.length());
            }
        };
        title.setFont(font(13, Font.BOLD));
        title.setForeground(INK);
        add(title);

        JButton close = new JButton("×") {
            @Override
            protected void paintComponent(Graphics graphics) {
                if (hasFocus() || getModel().isRollover()) {
                    Graphics2D g = antialias(graphics);
                    g.setColor(ACCENT_SOFT);
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    if (hasFocus()) {
                        g.setColor(ACCENT);
                        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                    }
                    g.dispose();
                }
                super.paintComponent(graphics);
            }
        };
        close.setUI(new BasicButtonUI());
        close.setOpaque(false);
        close.setContentAreaFilled(false);
        close.setFocusPainted(false);
        close.setRolloverEnabled(true);
        close.setForeground(MUTED);
        close.setFont(font(17, Font.PLAIN));
        close.setBorder(BorderFactory.createEmptyBorder());
        close.setPreferredSize(new Dimension(23, 23));
        close.setToolTipText("Close tab");
        close.getAccessibleContext().setAccessibleName("Close tab");
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(event -> {
            int index = tabPane.indexOfTabComponent(this);
            if (index >= 0 && taskPanel.canClose()) {
                tabPane.removeTabAt(index);
                if (tabPane.getTabCount() == 0) {
                    ClickedTrim = Single_ModeQC = Comprative_ModeQC = 0;
                    ClickedBarcode = ClickedSamToFastq = ClickedFast5ToFastq = 0;
                }
                taskPanel.setShouldRun(false);
                Thread thread = taskPanel.getThread();
                if (thread != null && thread.isAlive()) {
                    try {
                        queue.StopRunningTask();
                    } catch (InterruptedException ex) {
                        Logger.getLogger(TabComponents.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }
        });
        add(close);
    }
}
