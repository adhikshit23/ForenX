import menu.AppState;
import menu.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point for the Secure Digital Evidence & Investigation Management System.
 * Launches the Java Swing desktop application.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }

        AppState sharedState = new AppState();
        SwingUtilities.invokeLater(() -> new LoginFrame(sharedState).setVisible(true));
    }
}
