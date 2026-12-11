package collabhub;

import collabhub.ui.LoginFrame;
import collabhub.ui.Theme;

import javax.swing.*;

/**
 * CollabHub — a student innovation & project collaboration platform.
 * Pure Java desktop application (Swing). No external dependencies.
 *
 * Run:  java -jar CollabHub.jar
 * Data: ~/.collabhub/data.json  (override with -Dcollabhub.home=/path)
 */
public class Main {
    public static void main(String[] args) {
        Theme.install();
        AppContext ctx;
        try {
            ctx = new AppContext();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "CollabHub could not open its data folder:\n" + ex.getMessage(),
                    "CollabHub — startup error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }
}
