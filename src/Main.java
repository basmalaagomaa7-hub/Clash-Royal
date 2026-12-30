import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * ADDED (was in the first class diagram, missing in v2): program entry point.
 * Creates the window and starts the match.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame frame = new JFrame("Clash Royale 2D");
                GamePanel panel = new GamePanel();
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.add(panel);
                frame.pack();
                frame.setResizable(false);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
                panel.startGame();
            }
        });
    }
}
