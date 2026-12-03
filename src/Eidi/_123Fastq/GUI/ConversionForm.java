package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

public final class ConversionForm extends JPanel {
    private final JPanel progress = new JPanel(new BorderLayout());

    public ConversionForm(String description, String inputLabel, JTextField input, JButton browseInput,
            JTextField output, JButton browseOutput, JButton convert, JButton stop) {
        setLayout(new BorderLayout());
        setBackground(CANVAS);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel content = new JPanel(new BorderLayout(0, 14));
        card(content, 19);
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.setOpaque(false);
        heading.add(label("Input and output", 20, Font.BOLD, INK), BorderLayout.NORTH);
        heading.add(label(description, 13, Font.PLAIN, MUTED), BorderLayout.CENTER);
        content.add(heading, BorderLayout.NORTH);

        JPanel entries = new JPanel();
        entries.setOpaque(false);
        entries.setLayout(new BoxLayout(entries, BoxLayout.Y_AXIS));
        entries.add(fileRow(inputLabel, input, browseInput));
        entries.add(Box.createVerticalStrut(12));
        entries.add(fileRow("Output FASTQ", output, browseOutput));
        content.add(entries, BorderLayout.CENTER);

        JPanel controls = new JPanel(new BorderLayout(0, 10));
        controls.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        button(convert, true);
        button(stop, false);
        actions.add(convert);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(stop);
        controls.add(actions, BorderLayout.NORTH);
        progress.setOpaque(false);
        controls.add(progress, BorderLayout.CENTER);
        content.add(controls, BorderLayout.SOUTH);
        add(content, BorderLayout.NORTH);
    }

    private JPanel fileRow(String name, JTextField field, JButton browse) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        JLabel title = label(name, 13, Font.BOLD, INK);
        title.setLabelFor(field);
        button(browse, false);
        browse.getAccessibleContext().setAccessibleName("Browse for " + name);
        JPanel entry = new JPanel(new BorderLayout(8, 0));
        entry.setOpaque(false);
        entry.add(field, BorderLayout.CENTER);
        entry.add(browse, BorderLayout.EAST);
        row.add(title, BorderLayout.NORTH);
        row.add(entry, BorderLayout.CENTER);
        return row;
    }

    public void showProgress(JProgressBar indicator) {
        progress.removeAll();
        if (indicator != null) {
            progress.add(indicator, BorderLayout.CENTER);
        }
        progress.revalidate();
        progress.repaint();
    }
}
