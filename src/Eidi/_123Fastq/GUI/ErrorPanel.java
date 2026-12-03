package Eidi._123Fastq.GUI;

import static Eidi._123Fastq.GUI.WorkspaceStyle.*;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

public class ErrorPanel extends MyJPanel {
    public ErrorPanel(String message) {
        setLayout(new BorderLayout());
        setBackground(CANVAS);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel error = new JPanel(new BorderLayout(0, 7));
        card(error, 18);
        error.add(label("Could not read the file", 19, Font.BOLD, WARNING), BorderLayout.NORTH);
        error.add(label(message, 14, Font.PLAIN, INK), BorderLayout.CENTER);
        add(error, BorderLayout.NORTH);
    }
}
